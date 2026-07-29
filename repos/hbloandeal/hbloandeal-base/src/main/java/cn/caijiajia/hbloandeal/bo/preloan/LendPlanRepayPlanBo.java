package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.*;

/**
 * 预借款还款计划相关信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanRepayPlanBo {

    //此处未计入息费优惠，实际费用以放款结果为准
    private String planDesc;

    //以借款3万元为例，供您参考
    private String preLoanRepayDetailExpenditure;

    //息费总计
    private String feeTitle;

    //还款计划标题：首期还款
    private String repayDetailKey;

    //还款计划公告
    private String repayDetailNotice;
}
