package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户住房公积金信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:34
 */
@Getter
@Setter
@Table(name = "customer_housing_fund_info")
public class CustomerHousingFundInfo {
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
     * 月缴纳额金额（分）
     */
    private Integer paymentAmountMonthly;
    /**
     * 缴纳基数（分）
     */
    private Integer paymentBase;
    /**
     * 授权码
     */
    private String authorizationCode;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
