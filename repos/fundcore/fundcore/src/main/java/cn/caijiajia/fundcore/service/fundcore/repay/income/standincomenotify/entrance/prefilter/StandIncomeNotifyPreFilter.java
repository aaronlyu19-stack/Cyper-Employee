package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

public interface StandIncomeNotifyPreFilter {

    List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context);

    boolean support(StandIncomeNotifyContext context);

    PreFilterScene scene();

    /**
     * 过滤还呗结清的分期
     *
     * @param notifyPlan
     * @return
     */
    default boolean filterNormalPayOffPlan(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftAmount() == 0
                && Objects.equals(notifyPlan.getStatus(), PAY_OFF.name());
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static enum PreFilterScene {
        REFUND_ORDER(9, "退货订单"),
         PRINCIPAL_INTEREST_GUARANTEE_FEE_1_PAY_OFF(10, "本息+保1结清"),
        PRINCIPAL_INTEREST_PAY_OFF(20, "本息结清"),
        PRINCIPAL_INTEREST_DAMAGE_FEE_PAY_OFF(30, "本息罚结清"),
        DEFAULT(99, "正常还款"),
        ;
        private int sort;
        private String msg;
    }
}
