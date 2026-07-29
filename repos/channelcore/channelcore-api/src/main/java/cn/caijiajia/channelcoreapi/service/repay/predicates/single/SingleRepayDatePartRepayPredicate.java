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
 * 单期还款日部分还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:02
 */
@Slf4j
@Component
public class SingleRepayDatePartRepayPredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
        //还款日 == 当前时间，并且还款金额小于未还金额
        if(Indicator.isFalse(repayConfig.getSupportPartRepayOnBillingDate())
                && repayCheckPlanBO.getRepaymentDate().compareTo(LocalDate.now()) == 0
                && repayCheckPlanBO.getRepayAmount() != 0
                && repayCheckPlanBO.getRepayAmount() < repayCheckPlanBO.getUnpaidAmount()){
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
        }
        return true;
    }
}
