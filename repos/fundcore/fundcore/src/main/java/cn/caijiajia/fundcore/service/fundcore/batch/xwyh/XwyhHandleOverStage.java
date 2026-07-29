package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.domain.StagePlan;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class XwyhHandleOverStage extends XwyhCommonPostLoanHandle {

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countAlreadyOverduePlanByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StagePlan> stagePlans = stagePlanService.getAlreadyOverduePlanByLimit(date, begin, limit);
        newBizFlowTask(stagePlans, date);
    }
}
