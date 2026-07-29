package cn.sunline.cls.base.facility.helper;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import org.springframework.stereotype.Component;

/**
 * 停息停费阈值辅助类
 * <p>
 * 根据借据 pen_stop_days 字段获取有效的停息天数阈值。
 * </p>
 * <p>
 * 匹配规则：
 * 1. pen_stop_days 有值且大于 0 -> 使用借据上固化的阈值
 * 2. pen_stop_days 为空或 <= 0 -> 使用产品配置（当前最新规则）
 * </p>
 */
@Component
public class TerminateValueHelper {

    /**
     * 获取有效停息天数阈值
     *
     * @param loan                  借据对象
     * @param productTerminateValue 产品配置的当前停息天数阈值
     * @return 有效停息天数阈值
     */
    public int getEffectiveTerminateValue(ClsLoan loan, int productTerminateValue) {
        // 借据上已固化停息天数 -> 使用固化值,预防用户还款时没有清除penStopDays
        if (loan.getPenStopDays() != null && loan.getPenStopDays() > 0 && loan.getLoanStatus() == LoanStatus.T) {
            return loan.getPenStopDays();
        }
        // 未固化 -> 使用产品配置
        return productTerminateValue;
    }
}
