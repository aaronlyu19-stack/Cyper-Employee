package cn.caijiajia.payment.repository.dto;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 交易信息
 */
@Getter
@Setter
@Table(name = "payment_trans_xd")
public class PaymentTransXdPo {

    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * payment交易流水号
     */
    private String orderNo;

    /**
     * 交易流水号，上游传过来的
     */
    private String bizSerial;

    /**
     * 业务code
     */
    private String bizCode;

    /**
     * 交易结果
     */
    private String result;

    /**
     * 交易完成时间
     */
    private Date finishAt;

    /**
     * 可用还款渠道列表
     */
    private String channelList;

    /**
     * 交易类型
     */
    private String transType;

    /**
     * 交易金额
     */
    private Long amount;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 银行卡卡号
     */
    private String cardNo;

    /**
     * 银行卡类型
     */
    private String cardType;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 异步标记
     */
    private String async;

    /**
     * 支付渠道编码
     */
    private String thirdPartyChannel;

    /**
     * 商户流水(payment->渠道)
     */
    private String thirdPartyMerchSerial;

    /**
     * 商户id
     */
    private String thirdPartyMerchId;

    /**
     * 结果响应信息
     */
    private String thirdPartyMessage;

    /**
     * 结果响应编码
     */
    private Integer hbCode;

    /**
     * 结果响应编码
     */
    private String thirdPartyCode;

    /**
     * 支付时间
     */
    private Date thirdPartyMerchDay;

    /**
     * 第三方支付流水(渠道->payment)
     */
    private String thirdPartySerial;

    /**
     * 手续费
     */
    private BigDecimal fee;

    /**
     * 请求参数
     */
    private String reqParam;

    /**
     * 扩展信息
     */
    private String extend;

    /**
     * 交易来源
     */
    private String transactionChannelSource;

    /**
     * 主体
     */
    private String entityType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;

    /**
     * 数据迁移标记
     */
    private Long outId;
}