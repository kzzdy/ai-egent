package com.lilei.leiaiagent.tools;

import com.alibaba.fastjson2.JSON;
import com.lilei.leiaiagent.domain.dto.POI;
import com.lilei.leiaiagent.service.api.AmapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * 酒店搜索工具
 * 用于搜索指定城市的酒店
 * 
 * @author lilei
 */
@Slf4j
@Component("hotelSearchTool")
public class HotelSearchTool implements Function<HotelSearchTool.Request, String> {
    
    private final AmapService amapService;
    
    public HotelSearchTool(AmapService amapService) {
        this.amapService = amapService;
    }
    
    @Override
    public String apply(Request request) {
        log.info("执行酒店搜索: city={}, keyword={}", request.city, request.keyword);
        
        try {
            Integer limit = request.limit != null ? request.limit : 10;
            List<POI> hotels = amapService.searchPOI(
                    request.city, 
                    request.keyword != null ? request.keyword : "酒店", 
                    "hotel", 
                    limit
            );
            
            if (hotels.isEmpty()) {
                return JSON.toJSONString(new Response(false, "未找到相关酒店", null));
            }
            
            return JSON.toJSONString(new Response(true, "查询成功，共找到" + hotels.size() + "家酒店", hotels));
        } catch (Exception e) {
            log.error("酒店搜索失败", e);
            return JSON.toJSONString(new Response(false, "搜索失败: " + e.getMessage(), null));
        }
    }
    
    /**
     * 工具请求参数
     */
    public record Request(
            String city,      // 城市名称
            String keyword,   // 搜索关键词（如：五星级、经济型等，可选）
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
