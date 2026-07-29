package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 还款提交业务对象
 *
 * @author: wuqingwu
 * @create: 2025/02/13 09:58
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepaySubmitBO extends BaseBO {

    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道还款流水号，用于唯一标识每一笔还款记录。
     */
    private String channelRepaySerial;
    /**
     * 内部还款流水号，用于唯一标识每一笔还款记录。
     */
    private String repaySerial;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 入账金额,还款成功后有值
     */
    private Integer incomeAmount;
    /**
     * 还款来源
     *
     * @see RepayWayEnum
     */
    private RepayWayEnum repayWay;
    /**
     * 渠道订单号，关联具体的贷款订单。
     */
    private String channelLoanId;

    /**
     * 渠道借款交易号
     */
    private String channelLendSerial;
    /**
     * 内部订单号，关联具体的贷款订单。
     */
    private String orderNo;
    /**
     * 放款资方
     */
    private String assetBank;
    /**
     * 资产包
     */
    private String assetId;
    /**
     * 还款期数，多期之间用逗号隔开。
     */
    private List<Integer> stages;
    /**
     * 银行卡号，用于还款的银行卡号码。
     */
    private String bankCardNo;
    /**
     * 渠道扩展参数，可选字段，用于存储渠道相关的额外扩展信息。
     */
    private RepayExtendInfo extendInfo;
    /**
     * 请求来源。
     */
    private String requestSource;
    /**
     * 还款状态
     */
    private RepayStatusEnum repayStatus;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;

}
