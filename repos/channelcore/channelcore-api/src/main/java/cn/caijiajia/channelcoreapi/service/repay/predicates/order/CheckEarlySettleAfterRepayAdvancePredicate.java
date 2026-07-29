package cn.caijiajia.channelcoreapi.service.repay.predicates.order;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Comparator;

/**
 * 提前还款后提前结清
 *
 * @author: wuqingwu
 * @create: 2025/02/11 14:45
 */
@Slf4j
@Component
public class CheckEarlySettleAfterRepayAdvancePredicate implements Predicate<RepayCheckOrderBO> {

    @Override
    public boolean apply(RepayCheckOrderBO repayCheckOrderBO) {
        RepayConfig repayConfig = repayCheckOrderBO.getRepayConfig();
        //提前结清  && 不支持
        if (BooleanUtils.isTrue(repayCheckOrderBO.getEarlyClearRepay()) &&
                Indicator.isFalse(repayConfig.getSupportEarlySettleAfterRepayAdvance())) {
            //校验是否存在提前还款分期,订单下应还款日在当天之后的最小期数的分期，不包含最后一期（最后一期若发生部分还款后再次还款不属于提前还款后的订单结清）
            Boolean result = repayCheckOrderBO.getAllPlanBos().stream()
                    .filter(stagePlanDom -> stagePlanDom.getRepaymentDate().compareTo(LocalDate.now()) > 0)
                    .filter(stagePlanDom -> stagePlanDom.getStageNo() < stagePlanDom.getTotalStage())
                    .min(Comparator.comparing(RepayCheckPlanBO::getStageNo))
                    .map(stagePlanDom -> !stagePlanDom.getAmount().equals(stagePlanDom.getUnpaidAmount()))
                    .orElse(false);
            if(BooleanUtils.isTrue(result)){
                throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
            }
        }
        return true;
    }
}
