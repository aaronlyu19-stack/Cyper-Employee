package cn.caijiajia.channelcoreapi.service.repay.predicates.clear;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 最后一期提前结清还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:10
 */
@Slf4j
@Component
public class SingleEarlyClearPredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        if (!Objects.equals(repayCheckPlanBO.getEarlyClearRepay(), Boolean.TRUE)) {
            return true;
        }
        RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
        //不支持
        if (Indicator.isFalse(repayConfig.getSupportEarlySettleOnLastPlan())) {
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
        }
        return true;
    }
}
