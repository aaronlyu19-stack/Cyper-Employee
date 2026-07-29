package cn.caijiajia.fundcore.job.cert;

import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.bo.cert.HistoryCertExcBo;
import cn.caijiajia.fundcore.bo.cert.HistoryCertTransferExcBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.CertDealFactory;
import cn.caijiajia.fundcore.service.certdeal.CertDealService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.cert
 * @BelongsProject: fundcore
 * @Description：历史放款&代偿凭证处理job （也可单指定某天处理）
 * @date 3/23/23 5:47 PM
 * @Version 1.0
 */
@Slf4j
@JobInfo(jobName = "historyCertTransferJob")
public class HistoryCertTransferJob extends JobExecutor {

    @Autowired
    private CertDealFactory certDealFactory;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    private static final String TARGET_DATE_KEY = "%s_history_cert_time";

    /**
     * 此job外部参数解释：job参数形式为：@ cn.caijiajia.fundcore.bo.cert.HistoryCertTransferExcBo
     *
     * @param externalData
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("放款&代偿历史凭证处理job外部参数:{}", externalData);
            if (StringUtils.isBlank(externalData)) {
                log.warn("历史放款&代偿凭证处理job执行外部参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            // 获取job执行参数
            HistoryCertTransferExcBo excBo = JSON.parseObject(externalData, HistoryCertTransferExcBo.class);

            // 文件转存流程参数
            String excBank = excBo.getExcBank();
            CertExternalData certExternalData = configs.getCertExternalDataMap().get(excBank);
            if (CollectionUtils.isNotEmpty(excBo.getCertType())) {
                certExternalData.setTypes(excBo.getCertType());
            }
            log.info("historyCertTransferJob执行参数:{}", JSON.toJSONString(certExternalData));
            String targetDateKey = String.format(TARGET_DATE_KEY, excBank);
            // 删除redisKey
            if(excBo.isDelRedisKey()){
                redisClient.getRedisOps().delete(targetDateKey);
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 根据资方bank获取对应文件处理实现
            CertDealService certDealService = certDealFactory.getHandlerService(excBank);

            // 获取执行时间
            if (CollectionUtils.isNotEmpty(excBo.getExcDay())) {
                excBo.getExcDay().stream().forEach(day -> {
                    // 执行指定日期
                    Date targetDay = DateUtils.stringToDate(day, DateStyle.YYYYMMDD.getValue());
                    certExternalData.setTargetDay(targetDay);
                    // 文件获取转存
                    certDealService.transferFile(certExternalData);
                });
            } else {
                HistoryCertExcBo historyCertExcBo = configs.getHistoryCertStartTimes().get(excBank);
                if (Objects.isNull(historyCertExcBo) || StringUtils.isBlank(historyCertExcBo.getStartAt()) || StringUtils.isBlank(historyCertExcBo.getEndAt())) {
                    log.warn("历史凭证执行为空，不执行:{}", excBank);
                }
                // 如果为空则代表指定从redis中获取开始执行时间，如果为空，则设置历史文件起始执行时间
                boolean hadTargetDate = redisClient.getRedisOps().hasKey(targetDateKey);
                String startTimeStr;
                if (hadTargetDate) {
                    // 设置执行时间，先判断缓存时间>=D-1 true 不执行
                    startTimeStr = redisClient.getRedisOps().opsForValue().get(targetDateKey);
                    log.info("历史凭证执行时间:{},{}", startTimeStr, excBank);
                    Date startTime = DateUtils.stringToDate(startTimeStr, DateStyle.YYYYMMDD.getValue());
                    Date endTime = DateUtils.stringToDate(historyCertExcBo.getEndAt(), DateStyle.YYYYMMDD.getValue());
                    if (!startTime.before(endTime)) {
                        log.warn("historyCertTransferJob历史执行已完成,{},{}", startTimeStr, historyCertExcBo.getEndAt());
                        return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
                    }
                } else {
                    startTimeStr = historyCertExcBo.getStartAt();
                }
                if (StringUtils.isBlank(startTimeStr)) {
                    log.warn("historyCertTransferJob历史执行时间异常-配置获取为空:{}", JSON.toJSONString(excBo));
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
                }
                Date targetDay = DateUtils.stringToDate(startTimeStr, DateStyle.YYYYMMDD.getValue());
                int days = Objects.nonNull(excBo.getDays()) ? excBo.getDays() : 1;
                for (int i = days; i > 0; i--) {
                    targetDay = DateUtils.addDay(targetDay, 1);
                    // 文件获取转存
                    certExternalData.setTargetDay(targetDay);
                    certDealService.transferFile(certExternalData);
                }
                // redis更新起始执行时间
                if (Objects.nonNull(targetDay)) {
                    redisClient.getRedisOps().opsForValue().set(targetDateKey, DateUtils.dateToString(targetDay, DateStyle.YYYYMMDD.getValue()));
                }
            }
        } catch (Exception e) {
            log.warn("historyCertTransferJob job executes error: ", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
