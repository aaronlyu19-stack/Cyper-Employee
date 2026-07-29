package cn.caijiajia.loancore.function.fee.repay;

import cn.caijiajia.loancore.function.bo.RechargeComponent;
import cn.caijiajia.loancore.function.util.IntegerUtil;

public class RepayRechargeFunction {

    /**
     * 根据应还变化计算调整。
     *
     * @param beforeSchd
     * @param beforeUnpaid
     * @param afterSchd
     * @return
     */
    public static RechargeComponent rechargeSchdAmount(Integer beforeSchd,
                                                       Integer beforeUnpaid,
                                                       Integer beforeAdjust,
                                                       Integer afterSchd) {
        Integer changeVal = IntegerUtil.minus(afterSchd, beforeSchd);
        RechargeComponent component = new RechargeComponent();
        //前值+变化值计算应值
        component.setSchdAmount(IntegerUtil.sum(beforeSchd ,changeVal));
        //前值+变化值计算调整值 默认调减
        component.setAdjustAmount(IntegerUtil.minus(beforeAdjust , changeVal));
        //前值+变化值计算未还值
        component.setUnpaidAmount(IntegerUtil.sum(beforeUnpaid , changeVal));
        return component;
    }

}
