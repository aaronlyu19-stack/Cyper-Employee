package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 还款结果查询
 *
 * @author: wuqingwu
 * @create: 2025/02/17 11:39
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayQueryResultBO {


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
    private RepayStatusEnum repayStatus;
    /**
     * 还款提交总金额，单位为分。
     */
    private Integer repayAmount;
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
     * 还款描述
     */
    private String repayDesc;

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
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * repayengine 还款申请更新时间
     */
    private Date updateAt;


    /**
     * 更新时间戳
     */
    private Long updateStamp;

    /**
     * 银行卡号，用于还款的银行卡号码。
     */
    private String bankCardNo;

    /**
     * 还款结果通知流水
     */
    private String repayNotifySerial;

}
