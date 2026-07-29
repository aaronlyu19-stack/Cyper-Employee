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
 * 单期还款日还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:01
 */
@Slf4j
@Component
public class SingleRepayDateRepayPredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
        //还款日 == 当前时间
        if(Indicator.isFalse(repayConfig.getSupportRepayOnBillingDate())
                && repayCheckPlanBO.getRepaymentDate().compareTo(LocalDate.now()) == 0){
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
        }
        return true;
    }
}
