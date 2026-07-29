package cn.caijiajia.fundcore.job.interest;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.interest.accrual.InterestAccrualService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

/**
 * 应计利息批量计提定时任务（支持分片）
 *
 * 功能说明：
 * 1. 每日凌晨执行（建议在02:00），计算当日的应计利息
 * 2. 查询指定资方未结清的所有分期计划
 * 3. 对每一笔分期计算当日应计利息并保存
 * 4. 支持分片执行，提高大数据量处理性能
 *
 * 调度配置示例：
 * {
 *   "accrualDate": "20251221",  // 计提日期，可选，默认为当日
 *   "fund": "ZZBANK"            // 资方代码，必填
 * }
 *
 * 分片说明：
 * - 在调度平台配置分片数（如：10片）
 * - 每个分片处理总数据的 1/N
 * - 分片策略：根据 stage_order_no 的哈希值取模分配
 *
 * @author huchen
 * @date 2025/12/21
 */
@Slf4j
@JobInfo(jobName = "interestAccrualBatchJob")
public class InterestAccrualBatchJob extends JobExecutor {

    @Autowired
    private InterestAccrualService interestAccrualService;

    /**
     * 执行批量计提任务（不分片）
     *
     * @param externalData JSON格式的外部参数
     * @return 任务执行结果
     */
    @Override
    public JobResult execute(String externalData) {
        InterestAccrualJobParam param = parseJobParam(externalData);
        String fund = param.getFund();
        DbKeyThreadlocalStore.setBankThreadLocal(fund);
        try {
            // 解析计提日期，默认当日
            LocalDate accrualDate = parseAccrualDate(param.getAccrualDate());

            log.info("开始执行应计利息批量计提任务（不分片）, accrualDate={}, fund={}", accrualDate, fund);
            interestAccrualService.batchCalculateAccrual(accrualDate, fund);
            log.info("应计利息批量计提任务执行成功, accrualDate={}, fund={}", accrualDate, fund);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("应计利息批量计提任务执行异常, fund={}", fund, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                    "应计利息批量计提失败: " + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 执行批量计提任务（分片版本）
     *
     * @param shardingContext 分片上下文
     * @param externalData JSON格式的外部参数
     * @return 任务执行结果
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        InterestAccrualJobParam param = parseJobParam(externalData);
        String fund = param.getFund();
        DbKeyThreadlocalStore.setBankThreadLocal(fund);

        // 获取分片信息
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();

        try {
            // 解析计提日期，默认当日
            LocalDate accrualDate = parseAccrualDate(param.getAccrualDate());

            log.info("开始执行应计利息批量计提任务（分片模式）, accrualDate={}, fund={}, 分片={}/{}",
                    accrualDate, fund, shardingItem, shardingTotal);

            // 调用分片计提方法
            interestAccrualService.batchCalculateAccrualWithSharding(accrualDate, fund, shardingItem, shardingTotal);

            log.info("应计利息批量计提任务执行成功（分片模式）, accrualDate={}, fund={}, 分片={}/{}",
                    accrualDate, fund, shardingItem, shardingTotal);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("应计利息批量计提任务执行异常（分片模式）, fund={}, 分片={}/{}",
                    fund, shardingItem, shardingTotal, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                    String.format("应计利息批量计提失败（分片%d/%d）: %s",
                            shardingItem, shardingTotal, e.getMessage()));
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 解析任务参数
     *
     * @param externalData JSON格式的外部参数
     * @return 任务参数对象
     */
    private InterestAccrualJobParam parseJobParam(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            throw new IllegalArgumentException("任务参数不能为空");
        }

        try {
            InterestAccrualJobParam param = JSONObject.parseObject(externalData, InterestAccrualJobParam.class);

            // 校验资方代码
            if (StringUtils.isBlank(param.getFund())) {
                throw new IllegalArgumentException("资方代码(fund)不能为空");
            }

            // 验证资方代码格式（只能包含大写字母）
            if (!param.getFund().matches("^[A-Z]+$")) {
                throw new IllegalArgumentException("资方代码格式不正确，只能包含大写字母: " + param.getFund());
            }

            return param;
        } catch (com.alibaba.fastjson.JSONException e) {
            log.error("解析任务参数失败, externalData={}", externalData, e);
            throw new IllegalArgumentException("任务参数JSON格式错误: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            // 参数验证异常，直接抛出
            throw e;
        } catch (Exception e) {
            log.error("解析任务参数异常, externalData={}", externalData, e);
            throw new RuntimeException("解析任务参数失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析计提日期
     *
     * @param accrualDateStr 日期字符串，格式：yyyyMMdd
     * @return 计提日期
     */
    private LocalDate parseAccrualDate(String accrualDateStr) {
        if (StringUtils.isEmpty(accrualDateStr)) {
            // 默认为当日
            return LocalDate.now();
        }
        try {
            return LocalDateUtils.stringToLocalDate(accrualDateStr, DateStyle.YYYYMMDD.getValue());
        } catch (Exception e) {
            throw new RuntimeException("日期参数解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 任务参数
     */
    @Data
    public static class InterestAccrualJobParam {
        /**
         * 计提日期，格式：yyyyMMdd
         * 不传则默认为前一日
         */
        private String accrualDate;

        /**
         * 资方代码，必填
         */
        private String fund;
    }
}
