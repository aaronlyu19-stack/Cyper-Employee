package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 当用户借款失败且借款流程已经结束时，因为 loancore 的问题导致订单未解锁，执行该 job 手动解锁订单。
 */
@Slf4j
@JobInfo(jobName = "cancelOrderByCreationSerialJobV2")
public class CancelOrderByCreationSerialJobV2 extends JobExecutor {

    private static final String CAPTION = "「手动执行取消订单Job」";

    @VisibleForTesting
    @Setter
    @Autowired
    private LoanCoreService loanCoreService;

    @Override
    public JobResult execute(String data) {
        List<String> bizSerialList = Arrays.stream(StringUtils.split(StringUtils.trimToEmpty(data), ","))
                .map(StringUtils::trimToNull)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<String> successList = Lists.newArrayList();
        List<String> failedList = Lists.newArrayList();
        for (String bizSerial : bizSerialList) {
            doCancelOrder(bizSerial, successList, failedList);
        }
        String resultDesc = "总:" + bizSerialList.size() + ";Y:" + successList.size() + ";N:" + failedList.size();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, resultDesc);
    }

    private void doCancelOrder(String bizSerial, List<String> successList, List<String> failedList) {
        try {
            loanCoreService.simpleCancelOrderV2(bizSerial, false, null, null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of(CAPTION + " 异常", bizSerial));
            failedList.add(bizSerial);
            return;
        }
        LELog.warn(log, null, () -> LogPayLoad.of(CAPTION + " 成功", bizSerial));
        successList.add(bizSerial);
    }
}
