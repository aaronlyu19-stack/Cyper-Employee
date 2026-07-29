package cn.caijiajia.channelcoreapi.service.repay.predicates.order;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款日提前结清
 *
 * @author: wuqingwu
 * @create: 2025/02/11 14:44
 */
@Slf4j
@Component
public class CheckEarlySettleOnRepayDatePredicate implements Predicate<RepayCheckOrderBO> {

    @Override
    public boolean apply(RepayCheckOrderBO repayCheckOrderBO) {
        RepayConfig repayConfig = repayCheckOrderBO.getRepayConfig();
        //提前结清 && 并且不支持还款日结清
        if(BooleanUtils.isTrue(repayCheckOrderBO.getEarlyClearRepay()) && Indicator.isFalse(repayConfig.getSupportEarlySettleOnRepayDate())){
            //过滤出还款日为当前日期
            List<RepayCheckPlanBO> checkPlanBOList = repayCheckOrderBO.getRepayPlanBos().stream()
                    .filter(item -> item.getRepaymentDate().compareTo(LocalDate.now()) == 0)
                    .collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(checkPlanBOList)){
                throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
            }
        }
        return true;
    }
}
