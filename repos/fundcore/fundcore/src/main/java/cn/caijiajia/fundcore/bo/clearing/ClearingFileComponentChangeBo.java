package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2022/3/14
 * @desc 二清成分变更BO
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClearingFileComponentChangeBo {

    private String stageOrderNo;
    
    private String loanNo;

    private String stageNo;
    
    private String fundRepaidTime;

    private String fundStatus;

    private RepayPlanAmountItemBo dueAmountItem;
    
    private RepayPlanActualAmountItemBo actualAmountItem;
}
