package cn.caijiajia.channelcoreapi.service.repay.predicates.single;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 单期逾期还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:00
 */
@Slf4j
@Component
public class SingleOverdueRepayPredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
        //还款日小于当前时间
        if(Indicator.isFalse(repayConfig.getSupportOverdueRepay())
                && repayCheckPlanBO.getRepaymentDate().compareTo(LocalDate.now()) < 0){
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
        }
        return true;
    }
}
