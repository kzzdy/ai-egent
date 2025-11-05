package com.lilei.leiaiagent.tools;

import com.alibaba.fastjson2.JSON;
import com.lilei.leiaiagent.domain.dto.POI;
import com.lilei.leiaiagent.service.api.AmapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * 餐厅搜索工具
 * 用于搜索指定城市的餐厅
 * 
 * @author lilei
 */
@Slf4j
@Component("restaurantSearchTool")
public class RestaurantSearchTool implements Function<RestaurantSearchTool.Request, String> {
    
    private final AmapService amapService;
    
    public RestaurantSearchTool(AmapService amapService) {
        this.amapService = amapService;
    }
    
    @Override
    public String apply(Request request) {
        log.info("执行餐厅搜索: city={}, keyword={}", request.city, request.keyword);
        
        try {
            Integer limit = request.limit != null ? request.limit : 10;
            List<POI> restaurants = amapService.searchPOI(
                    request.city, 
                    request.keyword != null ? request.keyword : "餐厅", 
                    "restaurant", 
                    limit
            );
            
            if (restaurants.isEmpty()) {
                return JSON.toJSONString(new Response(false, "未找到相关餐厅", null));
            }
            
            return JSON.toJSONString(new Response(true, "查询成功，共找到" + restaurants.size() + "家餐厅", restaurants));
        } catch (Exception e) {
            log.error("餐厅搜索失败", e);
            return JSON.toJSONString(new Response(false, "搜索失败: " + e.getMessage(), null));
        }
    }
    
    /**
     * 工具请求参数
     */
    public record Request(
            String city,      // 城市名称
            String keyword,   // 搜索关键词（如：川菜、火锅等，可选）
            Integer limit     // 返回数量限制（可选，默认10）
    ) {}
    
    /**
     * 工具响应结果
     */
    public record Response(
            boolean success,
            String message,
            List<POI> data
    ) {}
}
