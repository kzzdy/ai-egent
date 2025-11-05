package com.lilei.leiaiagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 第三方API配置类
 * 
 * @author lilei
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "api")
public class ApiConfig {
    
    /**
     * 高德地图API配置
     */
    private AmapConfig amap = new AmapConfig();
    
    /**
     * 聚合数据API配置
     */
    private JuheConfig juhe = new JuheConfig();
    
    @Data
    public static class AmapConfig {
        /**
         * 高德地图API Key
         */
        private String apiKey;
        
        /**
         * 高德地图API基础URL
         */
        private String baseUrl = "https://restapi.amap.com/v3";
        
        /**
         * 请求超时时间（秒）
         */
        private int timeout = 10;
    }
    
    @Data
    public static class JuheConfig {
        /**
         * 聚合数据API Key
         */
        private String apiKey;
        
        /**
         * 聚合数据API基础URL
         */
        private String baseUrl = "http://apis.juhe.cn";
        
        /**
         * 请求超时时间（秒）
         */
        private int timeout = 10;
    }
}
