package com.lilei.leiaiagent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.lilei.leiaiagent.config.ApiConfig;
import com.lilei.leiaiagent.domain.dto.GeoLocation;
import com.lilei.leiaiagent.domain.dto.POI;
import com.lilei.leiaiagent.domain.dto.WeatherInfo;
import com.lilei.leiaiagent.service.api.AmapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 高德地图API服务实现
 * 
 * @author lilei
 */
@Slf4j
@Service
public class AmapServiceImpl implements AmapService {
    
    private final WebClient webClient;
    private final ApiConfig apiConfig;
    
    public AmapServiceImpl(ApiConfig apiConfig) {
        this.apiConfig = apiConfig;
        this.webClient = WebClient.builder()
                .baseUrl(apiConfig.getAmap().getBaseUrl())
                .build();
    }
    
    @Override
    @Cacheable(value = "geocode", key = "#address + '_' + #city", unless = "#result == null")
    public GeoLocation geocode(String address, String city) {
        log.info("调用高德地图地理编码API: address={}, city={}", address, city);
        
        try {
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/geocode/geo")
                            .queryParam("key", apiConfig.getAmap().getApiKey())
                            .queryParam("address", address)
                            .queryParam("city", city != null ? city : "")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAmap().getTimeout()))
                    .block();
            
            return parseGeocodeResponse(response);
        } catch (Exception e) {
            log.error("地理编码失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    @Cacheable(value = "geocode", key = "#latitude + '_' + #longitude", unless = "#result == null")
    public GeoLocation reverseGeocode(Double latitude, Double longitude) {
        log.info("调用高德地图逆地理编码API: lat={}, lng={}", latitude, longitude);
        
        try {
            String location = longitude + "," + latitude;
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/geocode/regeo")
                            .queryParam("key", apiConfig.getAmap().getApiKey())
                            .queryParam("location", location)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAmap().getTimeout()))
                    .block();
            
            return parseReverseGeocodeResponse(response);
        } catch (Exception e) {
            log.error("逆地理编码失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    @Cacheable(value = "attractions", key = "#city + '_' + #keyword + '_' + #type", unless = "#result == null || #result.isEmpty()")
    public List<POI> searchPOI(String city, String keyword, String type, Integer limit) {
        log.info("调用高德地图POI搜索API: city={}, keyword={}, type={}", city, keyword, type);
        
        try {
            // 根据type映射高德地图的类型编码
            String types = mapPOIType(type);
            
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/place/text")
                            .queryParam("key", apiConfig.getAmap().getApiKey())
                            .queryParam("keywords", keyword)
                            .queryParam("city", city)
                            .queryParam("types", types)
                            .queryParam("offset", limit != null ? limit : 20)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAmap().getTimeout()))
                    .block();
            
            return parsePOIResponse(response);
        } catch (Exception e) {
            log.error("POI搜索失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    @Override
    @Cacheable(value = "weather", key = "#city", unless = "#result == null")
    public WeatherInfo getWeather(String city) {
        log.info("调用高德地图天气查询API: city={}", city);
        
        try {
            // 首先获取城市的adcode
            GeoLocation location = geocode(city, null);
            if (location == null || location.getAdcode() == null) {
                log.warn("无法获取城市{}的adcode", city);
                return null;
            }
            
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather/weatherInfo")
                            .queryParam("key", apiConfig.getAmap().getApiKey())
                            .queryParam("city", location.getAdcode())
                            .queryParam("extensions", "all")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAmap().getTimeout()))
                    .block();
            
            return parseWeatherResponse(response, city);
        } catch (Exception e) {
            log.error("天气查询失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    @Cacheable(value = "routes", key = "#origin + '_' + #destination", unless = "#result == null")
    public String planRoute(String origin, String destination) {
        log.info("调用高德地图路径规划API: origin={}, destination={}", origin, destination);
        
        try {
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/direction/driving")
                            .queryParam("key", apiConfig.getAmap().getApiKey())
                            .queryParam("origin", origin)
                            .queryParam("destination", destination)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiConfig.getAmap().getTimeout()))
                    .block();
            
            return response;
        } catch (Exception e) {
            log.error("路径规划失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 解析地理编码响应
     */
    private GeoLocation parseGeocodeResponse(String response) {
        JSONObject json = JSON.parseObject(response);
        if (!"1".equals(json.getString("status"))) {
            log.warn("地理编码失败: {}", json.getString("info"));
            return null;
        }
        
        JSONArray geocodes = json.getJSONArray("geocodes");
        if (geocodes == null || geocodes.isEmpty()) {
            return null;
        }
        
        JSONObject geocode = geocodes.getJSONObject(0);
        String[] location = geocode.getString("location").split(",");
        
        GeoLocation geoLocation = new GeoLocation();
        geoLocation.setLongitude(Double.parseDouble(location[0]));
        geoLocation.setLatitude(Double.parseDouble(location[1]));
        geoLocation.setFormattedAddress(geocode.getString("formatted_address"));
        geoLocation.setProvince(geocode.getString("province"));
        geoLocation.setCity(geocode.getString("city"));
        geoLocation.setDistrict(geocode.getString("district"));
        geoLocation.setAdcode(geocode.getString("adcode"));
        
        return geoLocation;
    }
    
    /**
     * 解析逆地理编码响应
     */
    private GeoLocation parseReverseGeocodeResponse(String response) {
        JSONObject json = JSON.parseObject(response);
        if (!"1".equals(json.getString("status"))) {
            log.warn("逆地理编码失败: {}", json.getString("info"));
            return null;
        }
        
        JSONObject regeocode = json.getJSONObject("regeocode");
        if (regeocode == null) {
            return null;
        }
        
        JSONObject addressComponent = regeocode.getJSONObject("addressComponent");
        
        GeoLocation geoLocation = new GeoLocation();
        geoLocation.setFormattedAddress(regeocode.getString("formatted_address"));
        geoLocation.setProvince(addressComponent.getString("province"));
        geoLocation.setCity(addressComponent.getString("city"));
        geoLocation.setDistrict(addressComponent.getString("district"));
        geoLocation.setAdcode(addressComponent.getString("adcode"));
        
        return geoLocation;
    }
    
    /**
     * 解析POI搜索响应
     */
    private List<POI> parsePOIResponse(String response) {
        List<POI> poiList = new ArrayList<>();
        
        JSONObject json = JSON.parseObject(response);
        if (!"1".equals(json.getString("status"))) {
            log.warn("POI搜索失败: {}", json.getString("info"));
            return poiList;
        }
        
        JSONArray pois = json.getJSONArray("pois");
        if (pois == null || pois.isEmpty()) {
            return poiList;
        }
        
        for (int i = 0; i < pois.size(); i++) {
            JSONObject poiJson = pois.getJSONObject(i);
            String[] location = poiJson.getString("location").split(",");
            
            POI poi = new POI();
            poi.setId(poiJson.getString("id"));
            poi.setName(poiJson.getString("name"));
            poi.setType(poiJson.getString("type"));
            poi.setAddress(poiJson.getString("address"));
            poi.setLongitude(Double.parseDouble(location[0]));
            poi.setLatitude(Double.parseDouble(location[1]));
            poi.setPhone(poiJson.getString("tel"));
            poi.setTags(poiJson.getString("tag"));
            poi.setBusinessHours(poiJson.getString("business_time"));
            
            poiList.add(poi);
        }
        
        return poiList;
    }
    
    /**
     * 解析天气响应
     */
    private WeatherInfo parseWeatherResponse(String response, String city) {
        JSONObject json = JSON.parseObject(response);
        if (!"1".equals(json.getString("status"))) {
            log.warn("天气查询失败: {}", json.getString("info"));
            return null;
        }
        
        JSONArray forecasts = json.getJSONArray("forecasts");
        if (forecasts == null || forecasts.isEmpty()) {
            return null;
        }
        
        JSONObject forecast = forecasts.getJSONObject(0);
        JSONArray casts = forecast.getJSONArray("casts");
        
        List<WeatherInfo.DailyForecast> dailyForecasts = new ArrayList<>();
        for (int i = 0; i < casts.size(); i++) {
            JSONObject cast = casts.getJSONObject(i);
            
            WeatherInfo.DailyForecast daily = new WeatherInfo.DailyForecast();
            daily.setDate(cast.getString("date"));
            daily.setDayOfWeek(cast.getString("week"));
            daily.setDayWeather(cast.getString("dayweather"));
            daily.setNightWeather(cast.getString("nightweather"));
            daily.setDayTemp(cast.getString("daytemp"));
            daily.setNightTemp(cast.getString("nighttemp"));
            daily.setDayWind(cast.getString("daywind"));
            daily.setNightWind(cast.getString("nightwind"));
            daily.setDayPower(cast.getString("daypower"));
            daily.setNightPower(cast.getString("nightpower"));
            
            dailyForecasts.add(daily);
        }
        
        WeatherInfo weatherInfo = new WeatherInfo();
        weatherInfo.setCity(city);
        weatherInfo.setForecasts(dailyForecasts);
        
        return weatherInfo;
    }
    
    /**
     * 映射POI类型到高德地图类型编码
     */
    private String mapPOIType(String type) {
        if (type == null) {
            return "";
        }
        
        return switch (type.toLowerCase()) {
            case "scenic", "attraction", "景点" -> "110000";  // 风景名胜
            case "restaurant", "food", "餐厅" -> "050000";   // 餐饮服务
            case "hotel", "accommodation", "酒店" -> "100000"; // 住宿服务
            case "shopping", "商场" -> "060000";              // 购物服务
            case "entertainment", "娱乐" -> "080000";         // 生活服务
            default -> "";
        };
    }
}
