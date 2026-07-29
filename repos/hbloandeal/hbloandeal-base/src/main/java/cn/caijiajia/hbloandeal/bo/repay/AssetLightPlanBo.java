package cn.caijiajia.hbloandeal.bo.repay;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:31 2018/5/17
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLightPlanBo {

    /** 轻资产订单 */
    private BankStageOrderBo order;

    /** 轻资产分期 */
    private BankStagePlanBo stagePlan;
}
