package cn.caijiajia.fundcore.bo.obtaindata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  根据身份证地址获取省市区编码
 *  @auth  ：majc 
 *  @date  ：2025/4/1
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DivisionCodeByIdAddressResp {

    /**
     * 省份编码
     */
    private String idProvinceCode;
    /**
     * 市编码
     */
    private String idCityCode;
    /**
     * 区编码
     */
    private String idAreaCode;
    /**
     * 省份
     */
    private String idProvince;
    /**
     * 市
     */
    private String idCity;

    /**
     * 区
     */
    private String idArea;
}
