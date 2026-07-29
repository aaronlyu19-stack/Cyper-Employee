package cn.caijiajia.channelcoreapi.service.repay.predicates.multi;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 全部逾期的多期还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:05
 */
@Slf4j
@Component
public class MultiAllOverduePredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        //逾期笔数 == 提交是分期笔数
        if(repayCheckPlanBO.getOverdueCnt().equals(repayCheckPlanBO.getInputTotalStage())){
            RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
            if(Indicator.isFalse(repayConfig.getSupportMultiOverdueRepayInOne())){
                throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
            }
        }
        return true;
    }
}
