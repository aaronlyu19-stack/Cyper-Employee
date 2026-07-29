package cn.caijiajia.customercenter.customer.po;


import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户电话号码信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:40
 */
@Getter
@Setter
@Table(name = "customer_mobile_info")
@NoArgsConstructor
public class CustomerMobileInfo {

    @Builder
    public CustomerMobileInfo(Long id, String uid, String customerNo, String channel, Boolean isValid, String mobile,
                              String mobileType, Date createdAt, Date updatedAt) {
        this.id = id;
        this.uid = uid;
        this.customerNo = customerNo;
        this.channel = channel;
        this.isValid = isValid;
        this.mobile = mobile;
        this.mobileType = mobileType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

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
     * 号码是否有效，例如是否能正常触达
     */
    private Boolean isValid;
    /**
     * 客户电话
     */
    private String mobile;
    /**
     * 号码类型:常用手机、单位座机、备用号码、家庭号码
     */
    private String mobileType;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
