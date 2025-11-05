package com.lilei.leiaiagent.tools;

import com.alibaba.fastjson2.JSON;
import com.lilei.leiaiagent.domain.dto.WeatherInfo;
import com.lilei.leiaiagent.service.api.AmapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * 天气查询工具
 * 用于查询指定城市的天气预报
 * 
 * @author lilei
 */
@Slf4j
@Component("weatherTool")
public class WeatherTool implements Function<WeatherTool.Request, String> {
    
    private final AmapService amapService;
    
    public WeatherTool(AmapService amapService) {
        this.amapService = amapService;
    }
    
    @Override
    public String apply(Request request) {
        log.info("执行天气查询: city={}", request.city);
        
        try {
            WeatherInfo weather = amapService.getWeather(request.city);
            
            if (weather == null) {
                return JSON.toJSONString(new Response(false, "未找到该城市的天气信息", null));
            }
            
            return JSON.toJSONString(new Response(true, "查询成功", weather));
        } catch (Exception e) {
            log.error("天气查询失败", e);
            return JSON.toJSONString(new Response(false, "查询失败: " + e.getMessage(), null));
        }
    }
    
    /**
     * 工具请求参数
     */
    public record Request(
            String city  // 城市名称
    ) {}
    
    /**
     * 工具响应结果
     */
    public record Response(
            boolean success,
            String message,
            WeatherInfo data
    ) {}
}
