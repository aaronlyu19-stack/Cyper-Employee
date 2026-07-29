package cn.caijiajia.fundcore.job.fix;


import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.List;

/**
 * 苏宁银行超放订单修复
 */
@Slf4j
@JobInfo(jobName = "snbankChaofangFixJob")
public class SnbankChaofangFixJob extends BatchHandleTaskExecutor {

    @Resource
    private SnbankStagePlanSyncService snbankStagePlanSyncService;

    //老订单号:新订单号:借据号,老订单号:新订单号:借据号,
    //by订单同步
    @Override
    protected void handleTaskByOther(String str){
        log.info("苏宁银行超放订单号：{}",str);
        List<String> orderNoList = Splitter.on(":").splitToList(str);
        String oldOrderNo = orderNoList.get(0);
        String newOrderNo = orderNoList.get(1);
        String loanNo = orderNoList.get(2); //借据号

        snbankStagePlanSyncService.updateLocalData(oldOrderNo, newOrderNo, loanNo);
    }
}
