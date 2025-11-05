package com.lilei.leiaiagent.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * POI（Point of Interest）兴趣点信息
 * 包括景点、餐厅、酒店等
 * 
 * @author lilei
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class POI implements Serializable {
    
    /**
     * POI ID
     */
    private String id;
    
    /**
     * 名称
     */
    private String name;
    
    /**
     * 类型（景点/餐厅/酒店等）
     */
    private String type;
    
    /**
     * 地址
     */
    private String address;
    
    /**
     * 纬度
     */
    private Double latitude;
    
    /**
     * 经度
     */
    private Double longitude;
    
    /**
     * 电话
     */
    private String phone;
    
    /**
     * 评分（0-5分）
     */
    private Double rating;
    
    /**
     * 标签（如：历史文化、川菜、五星级等）
     */
    private String tags;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 距离（米）
     */
    private Integer distance;
    
    /**
     * 图片URL
     */
    private String imageUrl;
}
