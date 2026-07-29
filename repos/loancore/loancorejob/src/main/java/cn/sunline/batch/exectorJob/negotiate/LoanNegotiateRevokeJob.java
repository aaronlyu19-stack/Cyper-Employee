package cn.sunline.batch.exectorJob.negotiate;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.own.batch.datamigrate.bo.LoanNegotiateRevokeExternalData;
import cn.sunline.cls.own.batch.negotiate.NegotiateRevokeService;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.service.SystemStatusService;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;


/**
 * <pre>
 * 协商还款订单逾期撤销任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
@JobInfo(jobName = "loanNegotiateRevokeJob")
public class LoanNegotiateRevokeJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());
    /**
     * 日切实例ID
     */
    private static final String CLS_DAILY_INST_ID = "1";

    @Autowired
    private NegotiateRevokeService negotiateRevokeService;
    @Autowired
    private RKbBatchInst rkbBatchInst;
    @Autowired
    private SystemStatusService globalManagementService;

    @Override
    public JobResult execute(String externalData) {
        LoanNegotiateRevokeExternalData externalDataBo = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, LoanNegotiateRevokeExternalData.class))
                .orElse(new LoanNegotiateRevokeExternalData());
        Integer shardingTotal = Optional.ofNullable(externalDataBo.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(externalDataBo.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }


    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            String info = String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem);
            log.info(info);

            LoanNegotiateRevokeExternalData externalDataBo = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, LoanNegotiateRevokeExternalData.class))
                    .orElse(new LoanNegotiateRevokeExternalData());

            externalDataBo.setShardingItem(shardingItem);
            externalDataBo.setShardingTotal(shardingTotal);
            // 因为要补罚息,要等日切完成之后再执行,不然撤销当天的罚息可能重复出
            // 检查日切是否完成
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            final boolean dailyCutComplete = this.checkDailyCutComplete();
            if (dailyCutComplete) {
                negotiateRevokeService.processNegotiateRevoke(externalDataBo);
            }
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 检查当天日切已执行完成
     * @return
     */
    private boolean checkDailyCutComplete() {
        KbBatchInst inst = rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID)).orElse(null);
        if (inst == null) {
            log.warn("loanNegotiateRevokeJob is waiting dailyCut complete");
            return false;
        }
        if (!JobStatusDef.COMPLETED.equals(inst.getJobStatus()) || !DateUtils.isSameDay(globalManagementService.getSystemStatus().getBizDate(), inst.getCompletedTime())) {
            log.warn("loanNegotiateRevokeJob is waiting dailyCut complete");
            return false;
        }
        return true;
    }

}
