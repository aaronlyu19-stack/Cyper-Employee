package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/6/19 14:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdRepayResultNotify implements Serializable {
    private static final long serialVersionUID = 7019474451669595147L;
    /**
     * 小赢用户标识
     */
    private String xyUserId;
    /**
     * 借款提现订单号
     */
    private String loanOrderId;
    /**
     * 还款来源
     * 1:主动还款通知（通过小赢平台操作的还款，有小赢的还款订单号）;
     * 2:代扣通知（不是通过小赢平台发起的还款）
     */
    private Integer repaySource;
    /**
     * 小赢还款订单号
     * 还款代扣通知可空
     */
    private String repayOrderId;
    /**
     * 合作方还款订单号
     */
    private String repayNo;
    /**
     * 还款状态
     * FAIL:还款失败;
     * SUCCESS:还款成功
     * PART_PAID部分已还（新增未上线）
     */
    private String status;
    /**
     * 状态描述
     * 还款成功： 返回success; 还款失败：返回失败原因
     */
    private String msg;
    /**
     * 还款总金额
     */
    private Integer repayAmount;
    /**
     * 还款期限
     * 多个期次’,’分隔
     */
    private String repayPeriods;


}
