package cn.caijiajia.channelcoreapi.api.job.recharge;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.impl.*;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapBuilder;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * <strong> 账务回灌文件加工 </strong>
 *
 * @author shaowei.duan
 * @date 2025-06-10
 */
public abstract class BaseRechargeReconFileJob extends JobExecutor {
    private static Logger logger = LoggerFactory.getLogger(BaseRechargeReconFileJob.class);

    @Override
    public JobResult execute(String externalData) {
        if (this.isSharding() == Indicator.Y) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "调度管理中心要配置为分片");
        }
        return exHandler(null, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        if (this.isSharding() == Indicator.N) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "调度管理中心要配置为不分片");
        }
        return exHandler(shardingContext, externalData);
    }

    /**
     * <strong>执行器</strong>
     *
     * @param shardingContext 分片
     * @param externalData    参数
     * @return 执行结果
     */
    protected JobResult exHandler(ShardingContext shardingContext, String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "入参不能为空");
        }
        final RechargeReconFileBO reconFileBO = JSON.parseObject(externalData, RechargeReconFileBO.class);
        if (StringUtils.isBlank(reconFileBO.getBatchNo())) {
            reconFileBO.setBatchNo(this.getBatchNo(reconFileBO));
        }
        if (reconFileBO.getStartDate() == null) {
            reconFileBO.setStartDate(DateUtil.beginOfDay(DateUtil.yesterday()).toLocalDateTime());
        }
        if (reconFileBO.getEndDate() == null) {
            reconFileBO.setEndDate(DateUtil.endOfDay(DateUtil.yesterday()).toLocalDateTime());
        }
        if (reconFileBO.getFileType() == null) {
            reconFileBO.setFileType(this.getFileType());
        }
        if (reconFileBO.getFileHeader() == null) {
            reconFileBO.setFileHeader(MapBuilder.<TradeBatchFileType, List<String>>create()
                    .put(TradeBatchFileType.CREDIT_FILE, CreditRechargeReconActuator.DEFAULT_FIELD_FORMAT_CREDIT_APPLY)
                    .put(TradeBatchFileType.LEND_FILE, LendRechargeReconActuator.DEFAULT_FIELD_FORMAT_LOAN_LEND)
                    .put(TradeBatchFileType.REPAY_FILE, RepayRechargeReconActuator.DEFAULT_FIELD_FORMAT_LOAN_REPAY)
                    .put(TradeBatchFileType.REPAY_PLAN_FILE, RepayPlanRechargeReconActuator.DEFAULT_FIELD_FORMAT_LOAN_TERM)
                    .put(TradeBatchFileType.COMPENSATE_FILE, CompensateRechargeReconActuator.DEFAULT_FIELD_FORMAT_LOAN_COMPENSATE)
                    .put(TradeBatchFileType.CONTRACT_FILE, ContractRechargeReconActuator.DEFAULT_FIELD_FORMAT_CONTRACT)
                    .put(TradeBatchFileType.CERT_FILE, CertRechargeReconActuator.DEFAULT_FIELD_FORMAT_CONTRACT)
                    .build());
        }
        reconFileBO.setFileTransfer(this.getFileTransfer());
        if (shardingContext != null) {
            reconFileBO.setShardingTotal(shardingContext.getShardingTotal())
                    .setShardingIndex(shardingContext.getShardingItem());
        }
        try {
            ValidateUtil.validate(reconFileBO);
            return handle(reconFileBO);
        } catch (Exception e) {
            logger.error("Job任务执行失败", e);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
    }

    /**
     * 默认批次号 RD_JSYH_20250615
     *
     * @param reconFileBO 文件处理对象BO
     * @return 默认批次号
     */
    protected String getBatchNo(RechargeReconFileBO reconFileBO) {
        return StrUtil.format("{}-{}", reconFileBO.getChannel(),
                DateUtil.format(DateUtil.yesterday(), "yyyyMMdd"));
    }

    /**
     * 执行逻辑
     *
     * @param reconFileBO 文件处理对象BO
     * @return 处理结果
     */
    protected abstract JobResult handle(RechargeReconFileBO reconFileBO);

    /**
     * 设置JOB执行哪些文件
     *
     * @return 文件列表
     */
    protected abstract List<TradeBatchFileType> getFileType();

    /**
     * 设置任务是否分片
     *
     * @return 是否分片 Y|N
     */
    protected abstract Indicator isSharding();

    /**
     * 文件操作类型
     *
     * @return 回灌 （I）、回传（O）
     */
    protected abstract TradeBatchFileTransfer getFileTransfer();
}
