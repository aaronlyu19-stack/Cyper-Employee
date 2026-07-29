package cn.caijiajia.fundcore.job.repay;

import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 还款消息补发job
 *
 * @author liuchenglong
 * @date 2022/11/02/14:08
 */
@Slf4j
@JobInfo(jobName = "repayMqRepushJob")
public class RepayMqRepushJob extends FundcoreJobExecutor {

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Override
    protected void executeInternal(String externalData) {
        RepayApplySubmitReq repayApplySubmitReq = JSON.parseObject(externalData, RepayApplySubmitReq.class);
        log.info("repayMqRepushJob repayApplySubmitReq:{}", JSON.toJSONString(repayApplySubmitReq));
        bankDockingProducer.sendBatchDeductNotify(repayApplySubmitReq);
    }
}
