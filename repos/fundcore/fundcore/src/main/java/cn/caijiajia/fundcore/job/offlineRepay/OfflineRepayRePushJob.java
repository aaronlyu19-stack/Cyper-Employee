package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
@JobInfo(jobName = "offlineRepayRePushJob")
public class OfflineRepayRePushJob extends FundcoreJobExecutor {

    @Autowired
    private IRepayService repayService;

    @Override
    protected void executeInternal(String externalData) {
        try {
            if (StringUtils.isNotBlank(externalData)) {
                List<RepayReq> repayReqs = JSONObject.parseArray(externalData, RepayReq.class);
                repayReqs.stream().forEach(repayReq -> repayService.repay(repayReq));
            }
        } catch (Exception e) {
            log.warn("offlineRepayRePushJob执行异常", e);
        }
    }
}
