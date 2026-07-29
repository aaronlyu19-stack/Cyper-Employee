package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户名下投保信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:36
 */
@Getter
@Setter
@Table(name = "customer_insurance_info")
public class CustomerInsuranceInfo {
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
     * 保单类型：寿险、意外保险
     */
    private String insuranceType;
    /**
     * 缴费金额(分)
     */
    private Integer paymentAmountYearly;
    /**
     * 保单影像id
     */
    private String insuranceImgId;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
