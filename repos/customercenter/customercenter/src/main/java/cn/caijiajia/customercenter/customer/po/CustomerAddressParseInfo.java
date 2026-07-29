package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

/**
 * 用户地址解析信息表
 *
 * @author 黄士民
 * @date 2024/5/13 20:31
 */
@Getter
@Setter
@Table(name = "customer_address_parse_info")
public class CustomerAddressParseInfo {
    /**
     * 自增主键ID
     */
    @Id
    private Long id;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 客户ID
     */
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    private String channel;
    /**
     * 解析类型（1：身份证号码，2：身份证地址，3：手机号，4：LBS地址等）
     */
    private Integer parseType;
    /**
     * 解析的值（身份证号码、身份证地址、手机号、LBS地址等）
     */
    private String parseValue;
    /**
     * 省份名称
     */
    private String provinceName;
    /**
     * 省份代码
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
     * 区/县名称
     */
    private String districtName;
    /**
     * 区/县代码
     */
    private String districtCode;
    /**
     * 详细地址
     */
    private String detailAddress;
    /**
     * 是否删除（1：是，0：否）
     */
    private Boolean isDeleted;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CustomerAddressParseInfo that = (CustomerAddressParseInfo) object;
        return Objects.equals(uid, that.uid) && Objects.equals(parseType, that.parseType) && Objects.equals(parseValue, that.parseValue) && Objects.equals(provinceName, that.provinceName) && Objects.equals(provinceCode, that.provinceCode) && Objects.equals(cityName, that.cityName) && Objects.equals(cityCode, that.cityCode) && Objects.equals(districtName, that.districtName) && Objects.equals(districtCode, that.districtCode) && Objects.equals(detailAddress, that.detailAddress) && Objects.equals(isDeleted, that.isDeleted);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, parseType, parseValue, provinceName, provinceCode, cityName, cityCode, districtName, districtCode, detailAddress, isDeleted);
    }
}