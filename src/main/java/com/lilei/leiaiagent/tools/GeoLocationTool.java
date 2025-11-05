package com.lilei.leiaiagent.tools;

import com.alibaba.fastjson2.JSON;
import com.lilei.leiaiagent.domain.dto.GeoLocation;
import com.lilei.leiaiagent.service.api.AmapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * 地理位置查询工具
 * 用于将地址转换为经纬度坐标
 * 
 * @author lilei
 */
@Slf4j
@Component("geoLocationTool")
public class GeoLocationTool implements Function<GeoLocationTool.Request, String> {
    
    private final AmapService amapService;
    
    public GeoLocationTool(AmapService amapService) {
        this.amapService = amapService;
    }
    
    @Override
    public String apply(Request request) {
        log.info("执行地理位置查询: address={}, city={}", request.address, request.city);
        
        try {
            GeoLocation location = amapService.geocode(request.address, request.city);
            
            if (location == null) {
                return JSON.toJSONString(new Response(false, "未找到该地址的位置信息", null));
            }
            
            return JSON.toJSONString(new Response(true, "查询成功", location));
        } catch (Exception e) {
            log.error("地理位置查询失败", e);
            return JSON.toJSONString(new Response(false, "查询失败: " + e.getMessage(), null));
        }
    }
    
    /**
     * 工具请求参数
     */
    public record Request(
            String address,  // 地址
            String city      // 城市（可选）
    ) {}
    
    /**
     * 工具响应结果
     */
    public record Response(
            boolean success,
            String message,
            GeoLocation data
    ) {}
}
