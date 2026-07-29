package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.DeductTagEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款结果推送
 *
 * @author: wuqingwu
 * @create: 2025/03/07 16:46
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayResultNotifyBO {


    /**
     * 还款流水号，用于唯一标识一笔还款记录。
     */
    private String repaySerial;
    /**
     * 还款流水号，用于唯一标识一笔还款记录。
     */
    private String channelRepaySerial;
    /**
     * 外部订单号，用于唯一标识一笔贷款订单。
     */
    private String channelLoanId;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 还款状态，取值如下：
     */
    private String repayStatus;
    /**
     * 还款状态，取值如下：
     *      * MANUAL_REPAY：主动还款
     *      * AUTO_DEDUCT：批扣
     *      * MANUAL_DEDUCT：人工扣款
     *      * AO_OFFLINE：线下还款
     */
    private String repayWay;
    /**
     * 还款提交总金额，单位为分。
     */
    private Integer repayAmount;
    /**
     * 渠道还款提交总金额，单位为分。
     */
    private Integer channelRepayAmount;
    /**
     * 还款成功金额，单位为分。记录该笔还款中成功还款的具体金额。
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额，单位为分。记录该笔还款中失败还款的具体金额。
     */
    private Integer repayFailedAmount;
    /**
     * 返现金额，单位为分。在还款过程中获得的返现金额。
     */
    private Integer rebackAmount;
    /**
     * 减免金额，单位为分。在还款过程中获得的减免金额。
     */
    private Integer reduceAmount;
    /**
     * 场景码
     */
    private String sceneCode;
    /**
     * 描述信息
     */
    private String msg;

    /**
     * 是否部分扣款
     * <ul>
     *     <li>Y：是</li>
     *     <li>N：否</li>
     * </ul>
     */
    private String partDeduct;
    /**
     * 还款成功明细列表，包含了每一笔还款成功的详细信息。
     */
    private List<RepayIncomeDetailBO> repayDetailList;

    /**
     * 借款流水号
     */
    private String lendSerial;
    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 还款结果是否已通知
     */
    private Indicator repayResultNoticeSuccess;

    /**
     * 人工扣款结果状态
     */
    private List<DeductTagEnum> deductTagList;

    /**
     * 订单信息
     */
    private StageOrderBO stageOrderInfo;

    /**
     * 银行卡号，用于还款的银行卡号码。
     */
    private String bankCardNo;

    /**
     * 请求来源：autodeduct：批扣；accountingoperation：运营平台；hbloandeal：主营；channel：渠道
     */
    private String requestSource;

    /**
     * 还款结果通知流水号
     */
    private String repayNotifySerial;
}
