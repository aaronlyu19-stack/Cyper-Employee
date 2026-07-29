package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;
import cn.caijiajia.channelcore.entity.webvo.defaults.Repay.RepayNotifyCompensateBO;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.repay.RepayNoticeService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 还款通知补偿Job
 * ��于补偿因网络抖动、渠道服务异常等原因导致还款结果通知推送失败的场景
 *
 * 使用方式：
 * 1. 通过 externalData 传入任务列表（JSON数组格式）
 * 2. 通过 confplus 配置 repay_notify_compensate_list
 * 3. 两者可以同时使用，会合并处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2026/01/29
 */
@Slf4j
@JobInfo(jobName = "repayNotifyCompensateJob")
public class RepayNotifyCompensateJob extends JobExecutor {

    @Resource
    private RepayRecordRepository repayRecordRepository;

    @Resource
    private RepayNoticeService repayNoticeService;

    @Resource
    private DataRepairRecordMapper dataRepairRecordMapper;

    @Resource
    private Configs configs;

    @Resource
    private ChannelConfigService channelConfigService;

    @Override
    public JobResult execute(String externalData) {
        log.info("repayNotifyCompensateJob executing...externalData:{}", externalData);

        // 生成批次号
        String batchNo = UuidUtil.uuid();
        log.info("repayNotifyCompensateJob batchNo:{}", batchNo);

        // 合并任务列表：从 externalData 和 confplus 两个来源读取
        List<RepayNotifyCompensateBO> taskList = Lists.newArrayList();

        // 1. 从 externalData 解析
        if (StringUtils.isNotBlank(externalData)) {
            try {
                List<RepayNotifyCompensateBO> externalTaskList = JSON.parseArray(externalData, RepayNotifyCompensateBO.class);
                if (CollectionUtils.isNotEmpty(externalTaskList)) {
                    taskList.addAll(externalTaskList);
                    log.info("repayNotifyCompensateJob loaded {} tasks from externalData", externalTaskList.size());
                }
            } catch (Exception e) {
                log.error("repayNotifyCompensateJob parse externalData error", e);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数解析失败: " + e.getMessage());
            }
        }

        // 2. 从 confplus 读取
        List<RepayNotifyCompensateBO> confplusList = configs.getRepayNotifyCompensateList();
        if (CollectionUtils.isNotEmpty(confplusList)) {
            taskList.addAll(confplusList);
            log.info("repayNotifyCompensateJob loaded {} tasks from confplus", confplusList.size());
        }

        // 检查任务列表是否为空
        if (CollectionUtils.isEmpty(taskList)) {
            log.warn("repayNotifyCompensateJob taskList is empty");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "任务列表为空，无需处理");
        }

        log.info("repayNotifyCompensateJob total taskList size:{}", taskList.size());

        int successCount = 0;
        int failCount = 0;

        // 遍历处理每个任务
        for (RepayNotifyCompensateBO task : taskList) {
            String channel = task.getChannel();
            String repaySerial = task.getRepaySerial();

            log.info("repayNotifyCompensateJob processing task, channel:{}, repaySerial:{}", channel, repaySerial);

            DataRepairRecord record = new DataRepairRecord();
            record.setBatchNo(batchNo);
            record.setBizKey("RepayNotify");
            record.setChannel(channel);
            record.setCreateBy("repayNotifyCompensateJob");
            record.setCreatedAt(new Date());
            record.setUpdateBy("repayNotifyCompensateJob");
            record.setUpdatedAt(new Date());

            try {
                // 参数校验
                if (StringUtils.isBlank(channel) || StringUtils.isBlank(repaySerial)) {
                    String errorMsg = "参数校验失败: channel或repaySerial为空";
                    log.warn("repayNotifyCompensateJob {}, channel:{}, repaySerial:{}", errorMsg, channel, repaySerial);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 查询 RepayRecord
                RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerial(channel, repaySerial);
                if (repayRecord == null) {
                    String errorMsg = "还款记录不存在";
                    log.warn("repayNotifyCompensateJob {}, channel:{}, repaySerial:{}", errorMsg, channel, repaySerial);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 设置 uid
                record.setUid(repayRecord.getUid());

                // 转换为 BO
                RepayRecordBO repayRecordBO = RepayMapping.INSTANCE.convertRepayRecordBO(repayRecord);

                // 生成新的 repayNotifySerial（仅内存使用，不更新数据库）
                String newRepayNotifySerial = IDUtils.genUUID();
                repayRecordBO.setRepayNotifySerial(newRepayNotifySerial);

                log.info("repayNotifyCompensateJob generated new repayNotifySerial, channel:{}, repaySerial:{}, newRepayNotifySerial:{}",
                        channel, repaySerial, newRepayNotifySerial);

                // 获取 RepayConfig
                RepayConfig repayConfig = channelConfigService.getRepayConfig(channel);
                if (repayConfig == null) {
                    String errorMsg = "渠道配置不存在";
                    log.warn("repayNotifyCompensateJob {}, channel:{}", errorMsg, channel);
                    record.setDealStatus("FAIL");
                    record.setMsg(errorMsg);
                    dataRepairRecordMapper.insertSelective(record);
                    failCount++;
                    continue;
                }

                // 执行推送
                boolean success = repayNoticeService.repayResultNotify(repayRecordBO, repayConfig);

                if (success) {
                    log.info("repayNotifyCompensateJob notify success, channel:{}, repaySerial:{}, newRepayNotifySerial:{}",
                            channel, repaySerial, newRepayNotifySerial);
                    record.setDealStatus("SUCCESS");
                    record.setMsg("推送成功");
                    successCount++;
                } else {
                    log.warn("repayNotifyCompensateJob notify failed, channel:{}, repaySerial:{}", channel, repaySerial);
                    record.setDealStatus("FAIL");
                    record.setMsg("推送失败");
                    failCount++;
                }

                // 保存扩展信息
                JSONObject extInfo = new JSONObject();
                extInfo.put("repaySerial", repaySerial);
                extInfo.put("newRepayNotifySerial", newRepayNotifySerial);
                extInfo.put("channel", channel);
                extInfo.put("uid", repayRecord.getUid());
                extInfo.put("orderNo", repayRecord.getOrderNo());
                extInfo.put("channelLoanId", repayRecord.getChannelLoanId());
                record.setExtInfo(extInfo.toJSONString());

                dataRepairRecordMapper.insertSelective(record);

            } catch (Exception e) {
                String errorMsg = "处理异常: " + e.getMessage();
                log.error("repayNotifyCompensateJob error, channel:{}, repaySerial:{}", channel, repaySerial, e);
                record.setDealStatus("FAIL");
                record.setMsg(errorMsg);
                dataRepairRecordMapper.insertSelective(record);
                failCount++;
            }
        }

        String resultMsg = String.format("批次号:%s, 总数:%d, 成功:%d, 失败:%d",
                batchNo, taskList.size(), successCount, failCount);
        log.info("repayNotifyCompensateJob finished, {}", resultMsg);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, resultMsg);
    }
}
