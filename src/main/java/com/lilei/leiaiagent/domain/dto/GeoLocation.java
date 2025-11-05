package com.lilei.leiaiagent.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 地理位置信息
 * 
 * @author lilei
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoLocation implements Serializable {
    
    /**
     * 纬度
     */
    private Double latitude;
    
    /**
     * 经度
     */
    private Double longitude;
    
    /**
     * 格式化地址
     */
    private String formattedAddress;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 地址编码（adcode）
     */
    private String adcode;
}
