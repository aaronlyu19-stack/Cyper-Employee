package cn.sunline.batch.exectorJob.datamigrate;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import cn.sunline.cls.own.batch.datamigrate.arch.LoanArchProcessService;
import cn.sunline.cls.own.batch.datamigrate.bo.ClsLoanArchExternalData;
import cn.sunline.cls.own.batch.datamigrate.enums.ArchType;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;


/**
 * <pre>
 * 归档订单数据任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
@JobInfo(jobName = "archLoanInfoJob")
public class ArchLoanInfoJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanArchProcessService loanArchProcessService;

    @Override
    public JobResult execute(String externalData) {
        ClsLoanArchExternalData clsLoanArchExternalData = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, ClsLoanArchExternalData.class))
                .orElse(new ClsLoanArchExternalData());
        Integer shardingTotal = Optional.ofNullable(clsLoanArchExternalData.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(clsLoanArchExternalData.getShardingItem()).orElse(0);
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

            ClsLoanArchExternalData clsLoanArchExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, ClsLoanArchExternalData.class))
                    .orElse(new ClsLoanArchExternalData());

            clsLoanArchExternalData.setShardingItem(shardingItem);
            clsLoanArchExternalData.setShardingTotal(shardingTotal);
            this.processArch(clsLoanArchExternalData);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 执行归档
     *
     * @param clsLoanArchExternalData
     * @throws InterruptedException
     */
    private void processArch(ClsLoanArchExternalData clsLoanArchExternalData) throws InterruptedException {
        String archType = clsLoanArchExternalData.getArchType();
        switch (ArchType.valueOf(archType)) {
            case ARCH_LOAN:
                loanArchProcessService.processArchLoanInfo(clsLoanArchExternalData);
                break;
            case ARCH_USER:
                loanArchProcessService.processArchUser(clsLoanArchExternalData);
                break;
            case DELETE_ARCHED_LOAN:
                loanArchProcessService.processDeleteLoanInfo(clsLoanArchExternalData);
                break;
            case ARCH_LOAN_SNAPSHOT:
                loanArchProcessService.processArchLoanSnapshot(clsLoanArchExternalData);
                break;
            case DELETE_ARCHED_LOAN_SNAPSHOT:
                loanArchProcessService.processDeleteLoanSnapshot(clsLoanArchExternalData);
                break;
            case ROLLBACK_ARCHED_LOAN:
                loanArchProcessService.processRollbackLoanInfo(clsLoanArchExternalData);
                break;
            default:
                log.info("not support archType");
        }

    }
}
