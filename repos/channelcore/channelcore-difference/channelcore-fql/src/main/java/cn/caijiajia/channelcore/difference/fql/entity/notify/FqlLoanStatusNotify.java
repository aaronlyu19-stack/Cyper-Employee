package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/8 20:26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlLoanStatusNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -3632580904847070861L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    private String openId;
    /**
     * 合作方账单id
     * 无账单id的合作方可通过“订单id+当前期数”映射为“账单id”进行传入
     */
    private String partnerRepayId;
    /**
     * 分期乐订单id
     */
    private String fqlOrderId;

    /**
     * 合作方订单id
     */
    private String partnerOrderId;

    /**
     * 订单还款状态
     * 未生成账单可以返回0，有账单后必填
     */
    private Integer repayState;

    /**
     * 账单子状态
     */
    private Integer repaySubstate;

    /**
     * 分期编号（当前期数）
     */
    private Integer fqIndex;

    /**
     * 总分期数
     */
    private Integer fqNum;

    /**
     * 当期已还金额(实际还款额)
     * 单位：元
     */
    private Double paidAmount;

    /**
     * 当期实际还款日
     * 已还清必填
     * 格式：yyyy-mm-dd
     * 例：2020-05-09
     */
    private String realRepayDate;

    /**
     * 当期应还金额
     * 当期综合费用+当期应还本金+当期逾期罚金-当期减免金额
     */
    private Double dueAmount;

    /**
     * 当期月供
     */
    private Double monPay;

    /**
     * 当期应还本金
     */
    private Double capitalAmount;

    /**
     * 当期综合费用
     * 当期综合费用 = 服务费+担保费
     * 单位：元
     */
    private Double feeAmount;

    /**
     * 服务费
     * 利息，综合费用的一部分
     * 单位：元
     */
    private Double serviceFee;

    /**
     * 担保费
     * 综合费用的一部分
     * 单位：元
     */
    private Double guaranteeFee;

    /**
     * 当期逾期罚金
     * 逾期必填
     * 单位：元
     */
    private Double penaltyAmount;

    /**
     * 当期开始逾期时间
     * 格式：yyyy-mm-dd
     */
    private String overdueDate;

    /**
     * 当期减免金额
     */
    private Double reduceAmount;

    /**
     * 当期还款日
     * 格式：yyyy-mm-dd
     */
    private String repayDate;

    /**
     * 提前结清违约金
     * 单位：元，保留两位小数
     */
    private Double ldAmount;

}
