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
 * 包含逾期、非逾期的多期还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:06
 */
@Slf4j
@Component
public class MultiIncludeOverduePredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        //逾期笔数 > 0 && 逾期笔数 != 提交是分期笔数
        if(repayCheckPlanBO.getOverdueCnt() > 0 && !repayCheckPlanBO.getOverdueCnt().equals(repayCheckPlanBO.getInputTotalStage())){
            RepayConfig repayConfig = repayCheckPlanBO.getRepayConfig();
            if(Indicator.isFalse(repayConfig.getSupportOverdueNormalRepayInOne())){
                throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS);
            }
        }
        return true;
    }
}
