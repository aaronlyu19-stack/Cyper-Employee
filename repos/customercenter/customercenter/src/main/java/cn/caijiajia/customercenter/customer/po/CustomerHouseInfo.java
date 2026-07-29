package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

/**
 * 客户房产信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:30
 */
@Getter
@Setter
@Table(name = "customer_house_info")
public class CustomerHouseInfo {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 用户ID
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
     * 房产地址
     */
    private String houseDetailAddress;
    /**
     * 房产属性：居住、金融、学区、户籍
     */
    private String houseProperty;
    /**
     * 产权：70、50
     */
    private Integer housePeriod;
    /**
     * 产证影像id
     */
    private String licenseImgId;
    /**
     * 房产购买时间
     */
    private Date purchaseDate;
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
        CustomerHouseInfo that = (CustomerHouseInfo) object;
        return Objects.equals(uid, that.uid) && Objects.equals(customerNo, that.customerNo) && Objects.equals(channel, that.channel) && Objects.equals(houseDetailAddress, that.houseDetailAddress) && Objects.equals(houseProperty, that.houseProperty) && Objects.equals(housePeriod, that.housePeriod) && Objects.equals(licenseImgId, that.licenseImgId) && Objects.equals(purchaseDate, that.purchaseDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, customerNo, channel, houseDetailAddress, houseProperty, housePeriod, licenseImgId, purchaseDate);
    }
}
