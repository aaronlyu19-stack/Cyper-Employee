package cn.caijiajia.channelcoreapi.api.job;

import cn.caijiajia.channelcoreapi.domain.ExternalData;
import cn.caijiajia.channelcoreapi.domain.fix.GuaranteeLimitRecoverData;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.file.ReconFileQueryService;
import cn.caijiajia.channelcoreapi.service.repay.RepayRecordService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 融担额度通过还款文件恢复额度任务
 * </pre>
 *
 * @author wangtaotao
 * @since 2025/11/7
 */
@Slf4j
@JobInfo(jobName = "guaranteeLimitRecoverByRepayFileJob")
public class GuaranteeLimitRecoverByRepayFileJob extends JobExecutor {

    @Autowired
    private ReconFileQueryService reconFileQueryService;
    @Autowired
    private RepayRecordService repayRecordService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 兼容手动启动场景
     *
     * @param externalData 外部参数
     * @return job执行结果
     */
    @Override
    public JobResult execute(String externalData) {
        ExternalData data = new ExternalData();
        if (StringUtils.isNotBlank(externalData)) {
            data = new Gson().fromJson(externalData, ExternalData.class);
        }
        Integer shardingTotal = Optional.ofNullable(data.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(data.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }

    /**
     * 执行任务
     *
     * @param shardingContext 分片参数
     * @param externalData    外部参数
     * @return job执行结果
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 解析入参
            GuaranteeLimitRecoverData guaranteeLimitRecoverData = JSON.parseObject(externalData, GuaranteeLimitRecoverData.class);
            guaranteeLimitRecoverData.setShardingTotal(ObjectUtils.defaultIfNull(shardingContext.getShardingTotal(), 1));
            guaranteeLimitRecoverData.setShardingItem(ObjectUtils.defaultIfNull(shardingContext.getShardingItem(), 0));
            if (guaranteeLimitRecoverData.getLimit() == null ||  guaranteeLimitRecoverData.getLimit() <= 0) {
                guaranteeLimitRecoverData.setLimit(1000);
            }
            ValidateUtil.validate(guaranteeLimitRecoverData);

            // 查询待恢复额度数据
            String channel = guaranteeLimitRecoverData.getChannel();
            Map<String, List<LoanRepayDetailFile>> needLimitRecoverData = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);
            Map<String, List<RepayRecord>> repayRecordMap = repayRecordService.getRepayRecordMap(channel, needLimitRecoverData);

            // 执行额度恢复
            riskAccountOperationService.limitRecoverByRepayDetailFile(channel, needLimitRecoverData, repayRecordMap);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("{} 发生中断异常", this.getClass().getName(), e);
            throw ExceptionUtils.innerError("发生中断异常: " + e.getMessage());
        }
    }


}
