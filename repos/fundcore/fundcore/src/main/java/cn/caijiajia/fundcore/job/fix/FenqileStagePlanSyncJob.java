package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 同步资方还款计划，针对资金订单状态已经同步为成功的订单
 * @author machi
 */
@Slf4j
@JobInfo
public class FenqileStagePlanSyncJob extends BatchHandleTaskExecutor {

    @Autowired
    private FenqileStagePlanSyncService fenqileStagePlanSyncService;

    //by日期同步
    @Override
    protected void handleTaskByDate(Date date) {
        fenqileStagePlanSyncService.execute(date);
    }

    //by订单同步
    @Override
    protected void handleTaskByOther(String str){
        log.info("分期乐同步资方还款计划订单号：{}",str);
        List<StageOrder> stageOrderList = fenqileStagePlanSyncService.queryOrderListByOrderNos(Splitter.on(",").splitToList(str));
        for (StageOrder order : stageOrderList) {
            fenqileStagePlanSyncService.buildBankStageOrderBo(order);
        }
    }

}

