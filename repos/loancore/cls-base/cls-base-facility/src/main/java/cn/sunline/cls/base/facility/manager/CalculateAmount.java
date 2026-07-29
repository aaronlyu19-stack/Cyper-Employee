package cn.sunline.cls.base.facility.manager;

import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTermLog;
import org.springframework.stereotype.Component;

@Component
public class CalculateAmount {

    /**
     * 获取还款金额
     *
     * @param clsSubTermLog 子分期日志
     * @return 还款金额
     */
    public static int getRepayAmount(ClsSubTermLog clsSubTermLog) {
        return DigitalUtils.plus(clsSubTermLog.getPaidPrinAdjust(),
                clsSubTermLog.getPaidIntAdjust(),
                clsSubTermLog.getPaidGuarFeeAdjust(),
                clsSubTermLog.getPaidPenAdjust()
                , clsSubTermLog.getPaidPreFeeAdjust());
    }
}
