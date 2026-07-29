package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * @author machi
 */
@JobInfo
public class FenqileStagePlanFixJob extends BatchHandleTaskExecutor {

    @Autowired
    private FenqileStagePlanService fenqileStagePlanService;

    @Override
    protected void handleTaskByDate(Date date) {
        fenqileStagePlanService.execute(date);
    }

    @Override
    protected void handleTaskByOther(String str){
        List<StageOrder> stageOrderList = fenqileStagePlanService.queryOrderListByOrderNos(Splitter.on(",").splitToList(str));
        for (StageOrder order : stageOrderList) {
            fenqileStagePlanService.syncRepayPlan(order);
        }
    }

}
