package cn.caijiajia.customercenter.base.resp.address;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import lombok.Data;

/**
 * 地址信息
 *
 * @author 黄士民
 * @date 2024/5/13 16:40
 */
@Data
public class CustomerParseAddressInfoResp {

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 解析类型 {@link cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum}
     */
    private CustomerParseAddressTypeEnum parseType;
    /**
     * 解析值
     */
    private String parseValue;
    /**
     * 身份证号码
     */
    private String idCardNo;
    /**
     * 身份证地址
     */
    private String idCardAddress;
    /**
     * 可移动的
     */
    private String mobile;
    /**
     * 公司名称
     */
    private String companyName;
    /**
     * IP
     */
    private String ip;
    /**
     * lbs地址
     */
    private String lbsAddress;
    /**
     * 用户勾选地址
     */
    private String userCheckAddress;
    /**
     * 网络代理地址
     */
    private String networkProxyAddress;
    /**
     * 省名
     */
    private String provinceName;
    /**
     * 省代码
     */
    private String provinceCode;
    /**
     * 城市名称
     */
    private String cityName;
    /**
     * 城市代码
     */
    private String cityCode;
    /**
     * 地区名称
     */
    private String districtName;
    /**
     * 区号
     */
    private String districtCode;
    /**
     * 住址
     */
    private String address;
    /**
     * 是否成功解析
     */
    private Boolean success;
}
