package cn.caijiajia.fundcore.feign.customercenter.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  客户地址信息, 省市区编码
 * @author 黄士民
 * @date 2025/11/17 10:05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDistrictCodeBo {

    private String parseAddress;
    private String provinceCode;
    private String cityCode;
    private String areaCode;
    private String province;
    private String city;
    private String area;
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
