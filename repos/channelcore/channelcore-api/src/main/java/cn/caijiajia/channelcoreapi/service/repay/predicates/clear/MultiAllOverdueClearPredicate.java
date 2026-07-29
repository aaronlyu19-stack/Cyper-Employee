package cn.caijiajia.channelcoreapi.service.repay.predicates.clear;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 全部逾期分期的多期结清
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:12
 */
@Slf4j
@Component
public class MultiAllOverdueClearPredicate implements Predicate<RepayCheckPlanBO> {

    @Override
    public boolean apply(RepayCheckPlanBO repayCheckPlanBO) {
        return true;
    }
}
