package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * lendengine 借款结果回调消息
 *
 * @author liuchenglong
 * @date 2025-02-28 11:27
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendResultMessage {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 借款提交流水号
     */
    private String submitBizSerial;
    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 分期数
     */
    private Integer stage;
    /**
     * 借款订单数
     */
    private Integer lendOrders;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 订单号 第一笔创建的订单号
     */
    private String firstOrderNo;
    /**
     * 借款时间
     */
    private Long lendTime;
    /**
     * 借款结果时间
     */
    private Long lendResultTime;
    /**
     * 借款卡尾号
     */
    private String lendCardTailNo;
    /**
     * 还款卡尾号
     */
    private String repayCardTailNo;
    /**
     * 还款时间
     */
    private String repayDate;
    /**
     * 还款金额
     */
    private String repayAmount;
    /**
     * 借款卡银行名称
     */
    private String lendCardBankName;
    /**
     * 触发器
     */
    private String trigger;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 可用额度
     */
    private Integer availableLimit;
    /**
     * 轻资产可用额度
     */
    private Integer creditAvailableLimit;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款产品
     */
    private String assetProductId;
    /**
     * 放款机构名称
     */
    private String assetBankName;


    /**
     * 下次还款日期
     */
    private String nextRepayDateStr;
    /**
     * 下次还款金额
     */
    private String nextRepayAmount;
    /**
     * 借款状态
     */
    private LendStatusCode lendStatus;
    /**
     * 借款失败原因
     */
    private String failedReason;

    /**
     * 是否是导流借款
     */
    private boolean dlLend;
    /**
     * 是否是审核超时
     */
    private boolean auditedOvertime;
    /**
     * 借款来源渠道
     */
    private String lendSource;
    /**
     * 扩展字段
     */
    private Map<String, Object> extField;

    /**
     * 借款卡ID
     */
    private String lendCardId;
    /**
     * 还款卡ID
     */
    private String repayCardId;
    /**
     * 借款交易编号
     */
    private String lendTransId;

    /**
     * 返现金额
     */
    private Integer rewardAmount;
    /**
     * 借款利率
     */
    private BigDecimal lendFeeRate;
    /**
     * 客户IRR
     */
    private BigDecimal customerIRR;
    /**
     * 借款申请时间
     */
    private Long applyTime;
    /**
     * 订单类型   NORMAL("普通订单"), PARENT("父订单"),CHILD("子订单");
     */
    private String orderType;
    /**
     * 轻重资产
     */
    private String assetType;

    /**
     * 借款金额  单位：元
     */
    private String lendAmountByYuan;

    /**
     * 还款金额 单位：元
     */
    private String repayAmountByYuan;

}
