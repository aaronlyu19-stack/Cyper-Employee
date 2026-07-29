package cn.caijiajia.repayengine.domain.bill.repayment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author shehong
 * @date 2018/11/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentStagePlanItem {
    /**
     * 分期编号
     */
    private String stagePlanNo;

    /**
     * 分期号
     */
    private Short stageNo;

    /**
     * 分期订单号
     */
    private String stageOrderNo;

    /**
     * 金额
     */
    private Integer amount;

    /**
     * 分期应还款日
     */
    private Date repaymentDate;

    private String repaymentBillNo;
}
