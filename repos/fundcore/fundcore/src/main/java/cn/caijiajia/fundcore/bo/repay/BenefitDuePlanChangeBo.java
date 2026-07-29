package cn.caijiajia.fundcore.bo.repay;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 应还成分变更
 *
 * @author yuboyang
 * @date 2023/3/6
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BenefitDuePlanChangeBo {
    private String stageOrderNo;

    private String loanNo;

    private int stageNo;
    //还款时间
    private Date fundRepaidTime;
    //应还成分
    private RepayPlanAmountItemBo dueAmountItem;
}
