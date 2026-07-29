package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.domain.StagePlan;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class XwyhHandleRepayStage extends XwyhCommonPostLoanHandle {

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countFundRepaySuccessPlanByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        // 查询到前一天同步给新网的还款分期
        List<StagePlan> stagePlans = stagePlanService.getFundRepaySuccessPlanByLimit(date, begin, limit);
        newBizFlowTask(stagePlans, date);
    }

}
