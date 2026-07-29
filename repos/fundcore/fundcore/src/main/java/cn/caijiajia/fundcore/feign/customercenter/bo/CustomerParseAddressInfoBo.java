package cn.caijiajia.fundcore.feign.customercenter.bo;

import cn.caijiajia.personas.common.enums.ParseTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户地址解析信息
 *
 * <p>用于地址解析服务，支持多种地址来源的解析，包括身份证地址、LBS定位地址、用户填写地址等</p>
 *
 * @author 黄士民
 * @date 2025/11/5 13:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerParseAddressInfoBo {

    // ==================== 解析配置信息 ====================
    /**
     * 解析类型枚举
     * 指定使用哪种方式进行地址解析（如身份证地址、LBS地址、用户填写地址等）
     */
    private ParseTypeEnum parseType;

    /**
     * 解析值
     * 待解析的地址字符串，具体内容根据parseType而定
     */
    private String parseValue;

    // ==================== 原始数据信息 ====================
    /**
     * 身份证号
     */
    private String idCardNo;

    /**
     * 身份证地址
     * 从身份证上获取的地址信息
     */
    private String idCardAddress;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * IP地址
     */
    private String ip;

    /**
     * LBS定位地址
     * 基于位置服务(Location Based Service)获取的地址
     */
    private String lbsAddress;

    /**
     * 用户填写的地址
     * 用户在表单中手动填写的地址信息
     */
    private String userCheckAddress;

    /**
     * 网络代理地址
     * 通过网络代理获取的地址信息
     */
    private String networkProxyAddress;

    // ==================== 解析结果信息 ====================
    /**
     * 省份名称
     * 解析后得到的省份名称，如"北京市"、"广东省"
     */
    private String provinceName;

    /**
     * 省份编码
     * 标准行政区划编码，6位数字，如"110000"（北京市）
     */
    private String provinceCode;

    /**
     * 城市名称
     * 解析后得到的城市名称，如"北京市"、"广州市"
     */
    private String cityName;

    /**
     * 城市编码
     * 标准行政区划编码，6位数字，如"110100"（北京市市辖区）
     */
    private String cityCode;

    /**
     * 区/县名称
     * 解析后得到的区县名称，如"东城区"、"天河区"
     */
    private String districtName;

    /**
     * 区/县编码
     * 标准行政区划编码，6位数字，如"110101"（东城区）
     */
    private String districtCode;

    /**
     * 完整地址
     * 解析后的完整地址字符串
     */
    private String address;

    // ==================== 解析状态信息 ====================
    /**
     * 解析是否成功
     * true: 解析成功，provinceName/cityName/districtName等字段已填充
     * false: 解析失败，可能是地址格式不正确或无法识别
     */
    private Boolean success;
}