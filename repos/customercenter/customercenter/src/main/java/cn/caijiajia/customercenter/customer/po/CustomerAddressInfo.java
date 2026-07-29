package cn.caijiajia.customercenter.customer.po;

import lombok.*;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户地址信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:11
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Table(name = "customer_address_info")
public class CustomerAddressInfo {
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
     * 地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址
     */
    private String addressType;
    /**
     * 详细地址
     */
    @Column(name = "detail_address")
    private String address;
    /**
     * 地址所在-省
     */
    private String province;
    /**
     * 地址所在-市
     */
    private String city;
    /**
     * 地址所在-区
     */
    private String countryTown;
    /**
     * LBS（经度）
     */
    private String longitude;
    /**
     * LBS（纬度）
     */
    private String latitude;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    public boolean isEmpty() {
        return StringUtils.isBlank(address) && StringUtils.isBlank(longitude) && StringUtils.isBlank(latitude)
                && StringUtils.isBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(countryTown);
    }
}
