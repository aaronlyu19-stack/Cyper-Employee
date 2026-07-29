package cn.caijiajia.payment.repository.dto;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 交易流水信息
 */
@Getter
@Setter
@Table(name = "trans_log_xd")
public class TransLogXdPo {

    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * 校验流水号
     */
    private String transSerial;

    /**
     * 交易类型
     */
    private String transType;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 银行卡类型
     */
    private String cardType;

    /**
     * 银行卡卡号
     */
    private String cardNo;

    /**
     * 银行卡信息
     */
    private String bankInfo;

    /**
     * 金额
     */
    private Integer amount;

    /**
     * 金额，大额
     */
    private Long largeAmount;

    /**
     * 场景码
     */
    private String bizCode;

    /**
     * 支付渠道编码
     */
    private String thirdPartyChannel;

    /**
     * 商户id
     */
    private String merchId;

    /**
     * 支付时间
     */
    private Date merchDate;

    /**
     * 商户流水(payment->渠道)
     */
    private String merchSerial;

    /**
     * 第三方支付时间
     */
    private Date thirdPartyDate;

    /**
     * 第三方支付流水(渠道->payment)
     */
    private String thirdPartySerial;

    /**
     * 第三方支付结果
     */
    private String thirdPartyResult;

    /**
     * 支付结果
     */
    private String result;

    /**
     * 结果响应编码
     */
    private Integer hbCode;

    /**
     * 结果响应编码
     */
    private Integer code;

    /**
     * 结果响应信息
     */
    private String message;

    /**
     * 映射消息
     */
    private String mappingMessage;

    /**
     * 扩展字段
     */
    private String extend;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;

    /**
     * 清算时间
     */
    private Date clearDate;

    /**
     * 清算状态
     */
    private String clearState;

    /**
     * 费用
     */
    private BigDecimal fee;

    /**
     * 第三方支付时间
     */
    private Date thirdPartyPayTime;

    /**
     * 业务流水
     */
    private String bizSerial;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * 主体
     */
    private String entityType;

    /**
     * 返单时间
     */
    private Date chargebackDate;

    /**
     * 重新提交时间
     */
    private Date redoSubmitDate;

    /**
     * 重复支持日期
     */
    private Date redoChargebackDate;

    /**
     * 订单终态时间
     */
    private Date finishAt;

    /**
     * 订单流水号
     */
    private String orderNo;

    /**
     * 真实交易渠道
     */
    private String realChannel;

    /**
     * 真实交易渠道费用
     */
    private BigDecimal realChannelCost;
}