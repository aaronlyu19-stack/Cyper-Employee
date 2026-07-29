package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.LoanRechargeService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 账务文件回灌任务
 *
 * @author wangzhicheng
 **/
@Slf4j
@JobInfo(jobName = "loanRechargeJob")
public class LoanRechargeJob extends JobExecutor {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private LoanRechargeService loanRechargeService;
    private static final String batchNoSuffix = "-0";


    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 分片
        Integer shardingItem = shardingContext.getShardingItem();

        log.info("开始执行账务文件回灌任务, 任务参数：{}", externalData);
        String[] strings = externalData.split(CommonSymbolConstant.COMMA);
        // 来源
        String source = strings[0];
        // 资金包
        String assetId = strings[1];
        // 重试标识
        String retryFlag = strings[2];
        // 批次号
        String batchNo = buildBatchNo(strings);
        try {
            loanRechargeService.run(source, batchNo, assetId, retryFlag, shardingItem);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception ex) {
            log.error("账务文件回灌任务执行出错", ex);
        }
        // 任务状态置失败
        daoFactory.getDao(ILoanRechargeTaskDao.class).updateHandleStatus(batchNo, FileTaskStatusEnum.READY.name(), FileTaskStatusEnum.FAIL.name());
        return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE + "JOB执行出错");

    }

    /**
     * 构建批次号
     *
     * @param strings 参数
     * @return 批次号
     */
    private String buildBatchNo(String[] strings) {

        String source = strings[0];
        String compensationBatchNo = strings.length == 4 ? strings[3] : null;

        String day = DateUtil.convertString(
                LocalDate.now().minusDays(1),
                DateUtil.YYYY_MM_DD
        );
        return Optional
                .ofNullable(compensationBatchNo)
                .orElse(StringUtils.join(
                        source,
                        CommonSymbolConstant.DASH,
                        day,
                        batchNoSuffix
                ));
    }

}
