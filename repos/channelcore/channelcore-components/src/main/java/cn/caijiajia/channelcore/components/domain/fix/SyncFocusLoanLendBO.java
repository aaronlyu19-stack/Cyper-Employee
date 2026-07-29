package cn.caijiajia.channelcore.components.domain.fix;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 借款记录渠道订单号修复对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class SyncFocusLoanLendBO {

    /**
     * 渠道放款流水号
     */
    private String serial;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 借款金额
     */
    private Long amount;
    /**
     * 借款期数
     */
    private Integer stage;
    /**
     * 借款状态
     */
    private String loanStatus;
    /**
     * 借款信息
     */
    private String message;
    /**
     * 借款卡号
     */
    private String bankCardNo;
    /**
     * 借款时间:yyyy-MM-dd HH:mm:ss
     */
    private String lendDate;
    /**
     * 创建时间:yyyy-MM-dd HH:mm:ss
     */
    private String createdAt;
    /**
     * 更新时间:yyyy-MM-dd HH:mm:ss
     */
    private String updatedAt;
    /**
     * 放款成功时间:yyyy-MM-dd HH:mm:ss
     */
    private String lentTime;
    /**
     * 结清时间:yyyy-MM-dd HH:mm:ss
     */
    private String payOffTime;
    /**
     * 渠道订单号
     */
    private String channelOrderNo;
    /**
     * 内部借款流水号
     */
    private String innerSerial;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 放款流程状态
     */
    private String status;
    /**
     * 交易模式
     */
    private String tradeModel;

}