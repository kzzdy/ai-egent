package com.lilei.leiaiagent.service.api;

import com.lilei.leiaiagent.domain.dto.GeoLocation;
import com.lilei.leiaiagent.domain.dto.POI;
import com.lilei.leiaiagent.domain.dto.WeatherInfo;

import java.util.List;

/**
 * 高德地图API服务接口
 * 
 * @author lilei
 */
public interface AmapService {
    
    /**
     * 地理编码：将地址转换为经纬度坐标
     * 
     * @param address 地址
     * @param city 城市（可选，用于提高准确性）
     * @return 地理位置信息
     */
    GeoLocation geocode(String address, String city);
    
    /**
     * 逆地理编码：将经纬度坐标转换为地址
     * 
     * @param latitude 纬度
     * @param longitude 经度
     * @return 地理位置信息
     */
    GeoLocation reverseGeocode(Double latitude, Double longitude);
    
    /**
     * 搜索POI（兴趣点）
     * 
     * @param city 城市
     * @param keyword 关键词
     * @param type POI类型（景点/餐厅/酒店等）
     * @param limit 返回数量限制
     * @return POI列表
     */
    List<POI> searchPOI(String city, String keyword, String type, Integer limit);
    
    /**
     * 查询天气预报
     * 
     * @param city 城市
     * @return 天气信息
     */
    WeatherInfo getWeather(String city);
    
    /**
     * 路径规划（驾车）
     * 
     * @param origin 起点（经度,纬度）
     * @param destination 终点（经度,纬度）
     * @return 路径信息（JSON字符串）
     */
    String planRoute(String origin, String destination);
}
