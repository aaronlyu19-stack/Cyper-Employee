package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Repay.RepayPollingTaskRecoveryBO;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

/**
 * <pre>
 * 还款轮询任务补偿Job
 * 用于补偿因系统问题导致还款提交时插入轮询任务失败的场景
 *
 * 使用方式：
 * 1. 通过 externalData 传入任务列表（JSON数组格式）
 * 2. 通过 confplus 配置 repay_polling_task_recovery_list
 * 3. 两者可以同时使用，会合并处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2026/01/28
 */
@Slf4j
@JobInfo(jobName = "repayPollingTaskRecoveryJob")
public class RepayPollingTaskRecoveryJob extends JobExecutor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Resource
    private RepaySyncStatusPipeline repaySyncStatusPipeline;

    @Resource
    private DataRepairRecordMapper dataRepairRecordMapper;

    @Resource
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("repayPollingTaskRecoveryJob executing...externalData:{}", externalData);

        // 生成批次号
        String batchNo = UuidUtil.uuid();
        log.info("repayPollingTaskRecoveryJob batchNo:{}", batchNo);

        // 合并任务列表：从 externalData 和 confplus 两个来源读取
        List<RepayPollingTaskRecoveryBO> taskList = Lists.newArrayList();

        // 1. 从 externalData 解析
        if (StringUtils.isNotBlank(externalData)) {
            try {
                List<RepayPollingTaskRecoveryBO> externalTaskList = JSON.parseArray(externalData, RepayPollingTaskRecoveryBO.class);
                if (CollectionUtils.isNotEmpty(externalTaskList)) {
                    taskList.addAll(externalTaskList);
                    log.info("repayPollingTaskRecoveryJob loaded {} tasks from externalData", externalTaskList.size());
                }
            } catch (Exception e) {
                log.error("repayPollingTaskRecoveryJob parse externalData error", e);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数解析失败: " + e.getMessage());
            }
        }

        // 2. 从 confplus 读取
        List<RepayPollingTaskRecoveryBO> confplusList = configs.getRepayPollingTaskRecoveryList();
        if (CollectionUtils.isNotEmpty(confplusList)) {
            taskList.addAll(confplusList);
            log.info("repayPollingTaskRecoveryJob loaded {} tasks from confplus", confplusList.size());
        }

        // 检查任务列表是否为空
        if (CollectionUtils.isEmpty(taskList)) {
            log.warn("repayPollingTaskRecoveryJob taskList is empty");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "任务列表为空，无需处理");
        }

        log.info("repayPollingTaskRecoveryJob total taskList size:{}", taskList.size());

        int successCount = 0;
        int failCount = 0;

        // 遍历处理每个任务
        for (RepayPollingTaskRecoveryBO task : taskList) {
            String channel = task.getChannel();
            String innerSerial = task.getInnerSerial();

            log.info("repayPollingTaskRecoveryJob processing task, channel:{}, innerSerial:{}", channel, innerSerial);

            DataRepairRecord record = new DataRepairRecord();
            record.setBatchNo(batchNo);
            record.setBizKey(innerSerial);
            record.setChannel(channel);
            record.setCreateBy("repayPollingTaskRecoveryJob");
            record.setCreatedAt(new Date());
            record.setUpdateBy("repayPollingTaskRecoveryJob");
            record.setUpdatedAt(new Date());

            try {
                // 参数校验
                if (StringUtils.isBlank(channel) || StringUtils.isBlank(innerSerial)) {
                    String errorMsg = "参数校验失败: channel或innerSerial为空";
                    log.warn("repayPollingTaskRecoveryJob {}, channel:{}, innerSerial:{}", errorMsg, channel, innerSerial);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 验证还款记录是否存在
                RepayOrder repayOrder = repayBasicService.queryByInnerSerial(innerSerial);
                if (repayOrder == null) {
                    String errorMsg = "还款记录不存在";
                    log.warn("repayPollingTaskRecoveryJob {}, innerSerial:{}", errorMsg, innerSerial);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 验证渠道是否匹配
                if (!channel.equals(repayOrder.getChannel())) {
                    String errorMsg = String.format("渠道不匹配, 传入channel:%s, 数据库channel:%s", channel, repayOrder.getChannel());
                    log.warn("repayPollingTaskRecoveryJob {}, innerSerial:{}", errorMsg, innerSerial);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    record.setUid(repayOrder.getUid());
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 设置 uid
                record.setUid(repayOrder.getUid());

                // 重新插入还款状态轮询任务
                JSONObject facts = new JSONObject();
                facts.put("innerSerial", innerSerial);

                String pipelineKey = StrUtil.format("{}{}{}", channel, JOIN_SYMBOL, innerSerial);
                distributedPipelineService.pushPipeline(
                    pipelineKey,
                    innerSerial,
                    null,
                    JSON.toJSONString(facts),
                    repaySyncStatusPipeline
                );

                log.info("repayPollingTaskRecoveryJob success, channel:{}, innerSerial:{}, pipelineKey:{}",
                    channel, innerSerial, pipelineKey);

                record.setDealStatus("SUCCESS");
                record.setMsg("还款轮询任务插入成功");
                record.setExtInfo(JSON.toJSONString(repayOrder));
                dataRepairRecordMapper.insertSelective(record);
                successCount++;

            } catch (Exception e) {
                String errorMsg = "处理异常: " + e.getMessage();
                log.error("repayPollingTaskRecoveryJob error, channel:{}, innerSerial:{}", channel, innerSerial, e);
                record.setDealStatus("FAIL");
                record.setMsg(errorMsg);
                dataRepairRecordMapper.insertSelective(record);
                failCount++;
            }
        }

        String resultMsg = String.format("批次号:%s, 总数:%d, 成功:%d, 失败:%d",
            batchNo, taskList.size(), successCount, failCount);
        log.info("repayPollingTaskRecoveryJob finished, {}", resultMsg);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, resultMsg);
    }
}