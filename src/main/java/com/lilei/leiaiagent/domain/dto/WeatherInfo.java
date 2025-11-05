package com.lilei.leiaiagent.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 天气信息
 * 
 * @author lilei
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherInfo implements Serializable {
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 天气预报列表
     */
    private List<DailyForecast> forecasts;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyForecast implements Serializable {
        /**
         * 日期（yyyy-MM-dd）
         */
        private String date;
        
        /**
         * 星期
         */
        private String dayOfWeek;
        
        /**
         * 白天天气
         */
        private String dayWeather;
        
        /**
         * 夜间天气
         */
        private String nightWeather;
        
        /**
         * 白天温度
         */
        private String dayTemp;
        
        /**
         * 夜间温度
         */
        private String nightTemp;
        
        /**
         * 白天风向
         */
        private String dayWind;
        
        /**
         * 夜间风向
         */
        private String nightWind;
        
        /**
         * 白天风力
         */
        private String dayPower;
        
        /**
         * 夜间风力
         */
        private String nightPower;
    }
}
