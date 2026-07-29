package cn.caijiajia.fundcore.job.esign.lanzhoubank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 兰州银行，T+1日批量上传T日放款成功订单
 * 支持补历史模式：从配置读取起止日期，从Redis读取当前进度，将当天增量和历史数据合并上传
 */
@Slf4j
@JobInfo(jobName = "lanzhouBankImageAndContractFileTransferJob")
public class LanzhoubankImageAndContractFileTransferJob extends BatchHandleTaskExecutor {

    /**
     * Redis key：补历史当前进度日期
     */
    private static final String BACKFILL_CURRENT_DATE_KEY = "fundcore:lanzhoubank:backfill:currentDate";
    /** 记录上一次配置的起止日期，用于检测配置是否变更 */
    private static final String BACKFILL_CONFIG_HASH_KEY = "fundcore:lanzhoubank:backfill:configHash";
    private static final String BACKFILL_FINISHED = "FINISHED";

    @Autowired
    private LanzhoubankEsignPushService lanzhoubankEsignPushService;

    @Autowired
    private Configs configs;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    /**
     * 支持参数格式：
     * 1. 空 → 当天日期查询和上传（如果配置了补历史，自动合并历史数据）
     * 2. 20260301 → 指定日期查询和上传
     * 3. 20260301-20260305 → 日期范围查询和上传
     * 4. 20260301|20260319 → 查0301订单，上传到0319目录
     * 5. 20260301-20260305|20260319 → 查0301~0305订单，上传到0319目录
     */
    @Override
    public void executeInternal(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            if (externalData.contains("|")) {
                handleWithUploadDate(externalData);
            } else if (externalData.contains("-")) {
                externalDataIsDate(externalData);
            } else {
                handleTaskByDate(DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD));
            }
        } else {
            // 无参数时检查是否有补历史配置
            if (isBackfillEnabled()) {
                executeWithBackfill();
            } else {
                handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
            }
        }
    }

    /**
     * 判断补历史是否启用：配置中有起止日期
     */
    private boolean isBackfillEnabled() {
        Map<String, String> backfillConfig = configs.getLanzhoubankBackfillConfig();
        if (MapUtils.isEmpty(backfillConfig)) {
            return false;
        }
        String startDate = backfillConfig.get("startDate");
        String endDate = backfillConfig.get("endDate");
        return StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate);
    }

    /**
     * 合并执行：当天增量 + 历史补录，统一目录、连续编号、一个ok文件
     *
     * 配置（confplus）：startDate、endDate、daysPerRun
     * 进度（Redis）：currentDate，每次执行成功后自动推进
     */
    private void executeWithBackfill() {
        Map<String, String> backfillConfig = configs.getLanzhoubankBackfillConfig();
        String startDateStr = backfillConfig.get("startDate");
        String endDateStr = backfillConfig.get("endDate");
        int daysPerRun = 10;
        if (StringUtils.isNotBlank(backfillConfig.get("daysPerRun"))) {
            daysPerRun = Integer.parseInt(backfillConfig.get("daysPerRun"));
        }

        Date configStartDate = DateUtils.stringToDate(startDateStr.trim(), DateStyle.YYYYMMDD);
        Date configEndDate = DateUtils.stringToDate(endDateStr.trim(), DateStyle.YYYYMMDD);

        if (configStartDate == null || configEndDate == null) {
            log.warn("兰州银行补历史日期格式不合法，startDate={}, endDate={}", startDateStr, endDateStr);
            handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
            return;
        }

        // 检测confplus配置是否变更，变更则重置进度（支持补完后修改起止日期重新补）
        String configHash = startDateStr.trim() + "_" + endDateStr.trim();
        String lastConfigHash = redisClient.getRedisOps().opsForValue().get(BACKFILL_CONFIG_HASH_KEY);
        if (!configHash.equals(lastConfigHash)) {
            log.info("兰州银行补历史配置变更，重置进度。旧配置={}, 新配置={}", lastConfigHash, configHash);
            redisClient.getRedisOps().opsForValue().set(BACKFILL_CONFIG_HASH_KEY, configHash);
            redisClient.getRedisOps().opsForValue().set(BACKFILL_CURRENT_DATE_KEY, startDateStr.trim());
        }

        // 从Redis读取当前进度
        String currentDateStr = redisClient.getRedisOps().opsForValue().get(BACKFILL_CURRENT_DATE_KEY);

        // 已补完，直接走当天增量逻辑
        if (BACKFILL_FINISHED.equals(currentDateStr)) {
            log.info("兰州银行补历史已完成，仅执行当天增量。修改confplus起止日期可自动开始新一轮补历史");
            handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
            return;
        }

        if (StringUtils.isBlank(currentDateStr)) {
            currentDateStr = startDateStr.trim();
            redisClient.getRedisOps().opsForValue().set(BACKFILL_CURRENT_DATE_KEY, currentDateStr);
        }

        Date currentDate = DateUtils.stringToDate(currentDateStr, DateStyle.YYYYMMDD);
        if (currentDate == null || currentDate.after(configEndDate)) {
            // 异常情况兜底
            redisClient.getRedisOps().opsForValue().set(BACKFILL_CURRENT_DATE_KEY, BACKFILL_FINISHED);
            log.info("兰州银行补历史已全部完成，仅执行当天增量");
            handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
            return;
        }

        String today = DateUtils.dateToString(DateTime.now().withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD);

        // 构建查询日期列表：当天 + 历史N天
        List<Date> queryDates = new ArrayList<>();
        queryDates.add(DateTime.now().withTimeAtStartOfDay().toDate());

        DateTime cursor = new DateTime(currentDate);
        DateTime limit = new DateTime(configEndDate);
        int dayCount = 0;
        while (!cursor.isAfter(limit) && dayCount < daysPerRun) {
            queryDates.add(cursor.withTimeAtStartOfDay().toDate());
            cursor = cursor.plusDays(1);
            dayCount++;
        }

        log.info("兰州银行补历史模式：当天={}, 历史进度={}~{}, 本次补{}天",
                today, currentDateStr,
                DateUtils.dateToString(new DateTime(currentDate).plusDays(dayCount - 1).toDate(), DateStyle.YYYYMMDD),
                dayCount);

        try {
            lanzhoubankEsignPushService.handleMultipleDates(queryDates, today);

            // 执行成功，更新Redis进度
            if (cursor.isAfter(limit)) {
                // 补完了，写入完成标记
                redisClient.getRedisOps().opsForValue().set(BACKFILL_CURRENT_DATE_KEY, BACKFILL_FINISHED);
                log.info("兰州银行补历史已全部完成");
            } else {
                // 推进到下一批
                String nextDateStr = DateUtils.dateToString(cursor.toDate(), DateStyle.YYYYMMDD);
                redisClient.getRedisOps().opsForValue().set(BACKFILL_CURRENT_DATE_KEY, nextDateStr);
                log.info("兰州银行补历史进度更新，下次从{}开始", nextDateStr);
            }
        } catch (Exception e) {
            log.error("兰州银行补历史执行异常，进度不更新，下次重试。当前进度currentDate={}", currentDateStr, e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "兰州银行补历史上传贷款影像文件异常");
        }
    }

    /**
     * 补历史订单：查询日期与上传目录日期分离
     * 格式：查询日期(范围)|上传日期
     */
    private void handleWithUploadDate(String externalData) {
        String[] parts = externalData.split("\\|");
        String queryDateStr = parts[0].trim();
        String uploadDateStr = parts[1].trim();

        try {
            LanzhoubankEsignPushService.setUploadDate(uploadDateStr);
            if (queryDateStr.contains("-")) {
                externalDataIsDate(queryDateStr);
            } else {
                handleTaskByDate(DateUtils.stringToDate(queryDateStr, DateStyle.YYYYMMDD));
            }
        } finally {
            LanzhoubankEsignPushService.clearUploadDate();
        }
    }

    @Override
    public void handleTaskByDate(Date date) {
        try {
            lanzhoubankEsignPushService.handleTaskByDate(date);
        } catch (Exception e) {
            log.error("兰州银行上传贷款影像文件异常", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "兰州银行上传贷款影像文件异常");
        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.LANZHOUBANK.name());
        return externalData;
    }

}
