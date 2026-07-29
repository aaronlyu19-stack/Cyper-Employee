package cn.caijiajia.channelcoreapi.service.repay.predicates.order;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 借款日提前结清
 *
 * @author: wuqingwu
 * @create: 2025/02/11 14:43
 */
@Slf4j
@Component
public class CheckEarlySettleOnLendingDatePredicate implements Predicate<RepayCheckOrderBO> {

    @Override
    public boolean apply(RepayCheckOrderBO repayCheckOrderBO) {
        //起息日为空，默认为支持
        if(repayCheckOrderBO.getFirstInterestDate() == null){
            return true;
        }
        RepayConfig repayConfig = repayCheckOrderBO.getRepayConfig();
        //借款日当天 && 提前结清 && 配置为不支持
        if(repayCheckOrderBO.getFirstInterestDate().compareTo(LocalDate.now()) == 0
                && repayCheckOrderBO.getEarlyClearRepay() && Indicator.isFalse(repayConfig.getSupportEarlySettleOnLendingDate())){
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
        }
        return true;
    }
}
