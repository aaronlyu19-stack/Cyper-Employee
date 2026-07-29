package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.constant.DailyParameterConstant;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.DailyCutQueryResp;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.processor.daily.LoanRechargeJobConfig;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 日切
 *
 * @author wangzhicheng
 **/
@Api("日切")
@RestController
public class DailyCutController {

    @Autowired
    private JobExecutionService jobExecutionService;

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 日切状态查询
     *
     * @param jobName 调度任务名称（必传）
     * @param stepName 步骤名（可选）
     * @param channel 渠道（可选）
     * @param assetId 资产ID（可选）
     * @return 日切状态
     */
    @GetMapping("/daily-cut/status")
    public DailyCutQueryResp queryDailyCutStatus(@RequestParam String jobName,
                                                 @RequestParam(required = false) String stepName,
                                                 @RequestParam(required = false) String channel,
                                                 @RequestParam(required = false) String assetId) {
        // 校验参数
        validateJobParameters(
                jobName,
                channel,
                assetId
        );
        // 获取执行状态
        int executionStatus = jobExecutionService.getExecutionStatus(
                jobName,
                stepName,
                buildJobParameters(jobName, channel, assetId)
        );
        return BaseResp.newSuccessResp(
                new DailyCutQueryResp().setData(executionStatus)
        );
    }

    /**
     * 校验参数
     *
     * @param jobName 任务名称
     * @param channel 渠道
     * @param assetId 资金包
     */
    private void validateJobParameters(String jobName, String channel, String assetId) {
        if (LoanRechargeJobConfig.JOB_NAME.equals(jobName)){
            ExceptionUtils.checkArgument(StringUtils.isNoneBlank(channel, assetId), "channel or assetId is required.");
        }
    }

    /**
     * 构建任务参数
     *
     * @param channel 渠道
     * @param assetId 资金包
     * @return 任务参数
     */
    private Map<String, String> buildJobParameters(String jobName,
                                                   String channel,
                                                   String assetId) {
        LocalDate processDate = dailyRepositoryProxy.getProcessDate();

        if (!StringUtils.equals(jobName, LoanRechargeJobConfig.JOB_NAME)){
            return Collections.singletonMap(DailyParameterConstant.PROCESS_DATE, processDate.toString());
        }

        return Stream.of(
                        new AbstractMap.SimpleEntry<>(DailyParameterConstant.PROCESS_DATE, processDate.toString()),
                        new AbstractMap.SimpleEntry<>(DailyParameterConstant.SOURCE, channel),
                        new AbstractMap.SimpleEntry<>(DailyParameterConstant.ASSET_ID, assetId),
                        new AbstractMap.SimpleEntry<>(DailyParameterConstant.BATCH_NO, generateBatchNo(channel)),
                        new AbstractMap.SimpleEntry<>(DailyParameterConstant.RETRY_FLAG, DailyParameterConstant.DEFAULT_RETRY_FLAG)
                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (v1, v2) -> v1,
                        LinkedHashMap::new
                ));
    }

    /**
     * 生成批次号
     *
     * @param channel 渠道
     * @return 批次号
     */
    private String generateBatchNo(String channel) {
        String day = DateUtil.convertString(
                LocalDate.now().minusDays(1),
                DateUtil.YYYY_MM_DD
        );
        return StringUtils.join(
                channel,
                CommonSymbolConstant.DASH,
                day,
                DailyParameterConstant.BATCH_NO_SUFFIX
        );
    }
}
