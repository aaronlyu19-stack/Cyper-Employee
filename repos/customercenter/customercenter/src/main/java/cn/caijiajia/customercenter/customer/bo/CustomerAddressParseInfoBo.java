package cn.caijiajia.customercenter.customer.bo;

import lombok.Data;

import java.util.Objects;

/**
 * 客户地址解析类bo
 *
 * @author 黄士民
 * @date 2024/5/13 21:20
 */
@Data
public class CustomerAddressParseInfoBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 客户ID
     */
    private String customerNo;
    private String channel;
    /**
     * 解析类型 （1：身份证号码，2：身份证地址，3：手机号，4：LBS地址等）
     */
    private Integer parseType;
    /**
     * 解析的值
     */
    private String parseValue;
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
    private String detailAddress;


    /**
     * 判断是否解析成功
     *
     * @return 返回结果
     */
    public boolean isParseSuccess() {
        return Objects.nonNull(this.getProvinceCode())
                && Objects.nonNull(this.getProvinceName());
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CustomerAddressParseInfoBo that = (CustomerAddressParseInfoBo) object;
        return Objects.equals(uid, that.uid) && Objects.equals(customerNo, that.customerNo) &&
                Objects.equals(channel, that.channel) && Objects.equals(parseType, that.parseType)
                && Objects.equals(parseValue, that.parseValue) && Objects.equals(provinceName, that.provinceName)
                && Objects.equals(provinceCode, that.provinceCode) && Objects.equals(cityName, that.cityName)
                && Objects.equals(cityCode, that.cityCode) && Objects.equals(districtName, that.districtName)
                && Objects.equals(districtCode, that.districtCode) && Objects.equals(detailAddress, that.detailAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, customerNo, channel, parseType, parseValue, provinceName, provinceCode, cityName, cityCode, districtName, districtCode, detailAddress);
    }

    @Override
    public String toString() {
        return "{" +
                "\"provinceName\":\"" + provinceName + "\"" +
                ", \"cityName\":\"" + cityName + '\"' +
                ", \"districtName\":\"" + districtName + '\"' +
                ", \"detailAddress\":\"" + detailAddress + '\"' +
                '}';
    }
}
