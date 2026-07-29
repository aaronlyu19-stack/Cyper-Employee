package cn.caijiajia.channelcoreapi.api.job.fix;

import cn.caijiajia.channelcoreapi.common.datafix.bo.CreditSupplementFixBO;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.mapper.CreditApplyRecordMapper;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;


/**
 * <pre>
 * 融担授信补件任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
@Slf4j
@JobInfo
public class GuaranteeCreditSupplementFixJob extends JobExecutor {

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private CreditApplyRecordMapper creditApplyRecordMapper;

    /**
     * <p>
     * 执行任务
     * </p>
     *
     * @param externalData 外部数据,JSON格式的CreditSupplementFixBO对象
     * @return 任务执行结果
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            // 验证输入参数
            if (StringUtils.isBlank(externalData)) {
                log.error("授信补件任务执行失败: 外部数据为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: 外部数据为空");
            }

            // 解析JSON数据
            final CreditSupplementFixBO creditSupplementFixBO = JSON.parseObject(externalData, CreditSupplementFixBO.class);

            // 验证解析结果
            if (creditSupplementFixBO == null) {
                log.error("授信补件任务执行失败: JSON解析失败, externalData: {}", externalData);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: 数据格式错误");
            }

            // 验证渠道信息
            if (StringUtils.isBlank(creditSupplementFixBO.getChannel())) {
                log.error("授信补件任务执行失败: 渠道信息为空, externalData: {}", externalData);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: 渠道信息缺失");
            }

            // 初始化授信流水号列表，如果为空则创建新的列表
            List<String> requestSerialList = creditSupplementFixBO.getRequestSerialList();
            if (requestSerialList == null) {
                requestSerialList = new ArrayList<>();
            }

            // 如果提供了时间范围，从数据库查询授信流水号并合并到列表中
            if (creditSupplementFixBO.getStartTime() != null && creditSupplementFixBO.getEndTime() != null) {

                // 校验时间范围的合法性
                if (creditSupplementFixBO.getStartTime().isAfter(creditSupplementFixBO.getEndTime())) {
                    log.error("授信补件任务执行失败: 开始时间晚于结束时间, startTime: {}, endTime: {}",
                            creditSupplementFixBO.getStartTime(), creditSupplementFixBO.getEndTime());
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                            "任务执行失败: 开始时间不能晚于结束时间");
                }

                // 校验时间跨度（限制最多30天，防止查询数据量过大）
                long daysBetween = ChronoUnit.DAYS.between(
                        creditSupplementFixBO.getStartTime(),
                        creditSupplementFixBO.getEndTime());
                if (daysBetween > 30) {
                    log.error("授信补件任务执行失败: 时间跨度过大, daysBetween: {} 天, startTime: {}, endTime: {}",
                            daysBetween, creditSupplementFixBO.getStartTime(), creditSupplementFixBO.getEndTime());
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                            "任务执行失败: 时间范围不能超过30天");
                }

                log.info("根据时间范围查询授信流水号, channel: {}, startTime: {}, endTime: {}, daysBetween: {} 天",
                        creditSupplementFixBO.getChannel(),
                        creditSupplementFixBO.getStartTime(),
                        creditSupplementFixBO.getEndTime(),
                        daysBetween);

                try {
                    long queryStartTime = System.currentTimeMillis();
                    List<String> serialsFromDb = creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                            creditSupplementFixBO.getChannel(),
                            creditSupplementFixBO.getStartTime(),
                            creditSupplementFixBO.getEndTime()
                    );
                    long queryElapsed = System.currentTimeMillis() - queryStartTime;

                    if (CollectionUtils.isNotEmpty(serialsFromDb)) {
                        int originalSize = requestSerialList.size();
                        int dbSize = serialsFromDb.size();

                        // 使用LinkedHashSet进行高效去重，时间复杂度O(n)
                        // 保持原有顺序，将数据库查询结果合并到现有列表中
                        Set<String> serialSet = new LinkedHashSet<>(requestSerialList);
                        serialSet.addAll(serialsFromDb);
                        requestSerialList = new ArrayList<>(serialSet);

                        int mergedSize = requestSerialList.size();
                        int duplicateCount = originalSize + dbSize - mergedSize;

                        log.info("从数据库查询到 {} 条授信流水号（耗时{}ms），原有{}条，合并后{}条，去重{}条",
                                dbSize, queryElapsed, originalSize, mergedSize, duplicateCount);
                    } else {
                        log.info("根据时间范围未查询到授信流水号（耗时{}ms）", queryElapsed);
                    }
                } catch (Exception e) {
                    log.error("查询授信流水号失败, channel: {}, startTime: {}, endTime: {}",
                            creditSupplementFixBO.getChannel(),
                            creditSupplementFixBO.getStartTime(),
                            creditSupplementFixBO.getEndTime(), e);
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: 查询授信流水号异常");
                }
            }

            // 如果最终的授信流水号列表为空，直接返回成功
            if (CollectionUtils.isEmpty(requestSerialList)) {
                log.warn("授信补件任务: 授信流水号列表为空, channel: {}", creditSupplementFixBO.getChannel());
                return JobResult.success();
            }

            // 获取业务流配置
            String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(Method.ASYNC_IMAGE.getMethod());
            if (StringUtils.isBlank(bizKeyFlow)) {
                log.error("授信补件任务执行失败: 未找到业务流配置, method: {}, channel: {}",
                        Method.ASYNC_IMAGE.getMethod(), creditSupplementFixBO.getChannel());
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: 业务流配置缺失");
            }

            // 处理每个授信流水号,使用异常隔离
            int successCount = 0;
            int failureCount = 0;
            List<String> failedSerials = new ArrayList<>();

            log.info("开始处理授信补件任务, 总共 {} 条流水号", requestSerialList.size());

            for (String requestSerial : requestSerialList) {
                // 跳过空的流水号
                if (StringUtils.isBlank(requestSerial)) {
                    log.warn("跳过空的授信流水号, channel: {}", creditSupplementFixBO.getChannel());
                    continue;
                }

                try {
                    CreditApplyContext creditApplyContext = new CreditApplyContext();
                    creditApplyContext.setApplySerial(requestSerial);
                    creditApplyContext.setChannel(creditSupplementFixBO.getChannel());

                    bizFlowService.runBizFlowV5(bizKeyFlow, RandomUtil.uuid(), creditApplyContext, Maps.newHashMap());
                    successCount++;
                    log.info("授信补件任务执行成功, requestSerial: {}, channel: {}",
                            requestSerial, creditSupplementFixBO.getChannel());

                } catch (Exception e) {
                    failureCount++;
                    failedSerials.add(requestSerial);
                    log.error("授信补件任务执行失败, requestSerial: {}, channel: {}",
                            requestSerial, creditSupplementFixBO.getChannel(), e);
                }
            }

            log.info("授信补件任务执行完成, 总数: {}, 成功: {}, 失败: {}, 失败流水号: {}",
                    successCount + failureCount, successCount, failureCount, failedSerials);

            // 如果有失败的,返回部分成功的结果
            if (failureCount > 0) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                        String.format("任务部分执行失败: 成功 %d 条,失败 %d 条,失败流水号: %s",
                                successCount, failureCount, String.join(",", failedSerials)));
            }

            return JobResult.success();
        } catch (Exception e) {
            log.error("授信补件任务执行失败, externalData: {}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: " + e.getMessage());
        }
    }
}
