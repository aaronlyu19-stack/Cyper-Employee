package cn.caijiajia.fundcore.job.cert;

import cn.caijiajia.filegw.common.req.HistoryDaysTransferReq;
import cn.caijiajia.filegw.common.vo.DateNode;
import cn.caijiajia.fundcore.bo.cert.HistoryCertExcBo;
import cn.caijiajia.fundcore.bo.cert.HistoryCertTransferExcBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.feign.filegw.FilegwFeignClient;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author cyt
 * @BelongsPackage: cn.caijiajia.fundcore.job.cert
 * @BelongsProject: fundcore
 * @Description：文件网关中历史放款&代偿凭证处理job
 * @date 2023/3/28 5:47 PM
 * @Version 1.0
 */
@Slf4j
@JobInfo(jobName = "historyFileGwTransferJob")
public class HistoryFileGwTransferJob extends JobExecutor {

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    private static final String TARGET_DATE_KEY = "%s_history_filegw_cert_time";

    /**
     * 此job外部参数解释：job参数形式为：@ cn.caijiajia.fundcore.bo.cert.HistoryCertTransferExcBo
     *
     * @param externalData
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("historyFileGwTransferJob放款&代偿历史凭证处理job外部参数:{}", externalData);
            if (StringUtils.isBlank(externalData)) {
                log.warn("historyFileGwTransferJob历史放款&代偿凭证处理job执行外部参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            // 获取job执行参数
            HistoryCertTransferExcBo excBo = JSON.parseObject(externalData, HistoryCertTransferExcBo.class);

            // 文件转存流程参数
            String excBank = excBo.getExcBank();
            HistoryCertExcBo historyCertExcBo = configs.getHistoryCertStartTimes().get(excBank);
            Integer days = excBo.getDays();
            // 最多不超过10天的文件补传
            String redisBankKey = String.format(TARGET_DATE_KEY, excBank);
            // 删除redisKey
            if (excBo.isDelRedisKey()) {
                redisClient.getRedisOps().delete(redisBankKey);
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            String startDateStr = redisClient.getRedisOps().opsForValue().get(redisBankKey);
            String yyyyMMddValue = DateStyle.YYYYMMDD.getValue();
            if (days != null && days < 15) {
                Date endDate = DateUtils.stringToDate(historyCertExcBo.getEndAt(), yyyyMMddValue);
                // 需要补传的范围
                List<DateNode> dateNodeList = Lists.newArrayList();
                if (StringUtils.isBlank(startDateStr)) {
                    startDateStr = historyCertExcBo.getStartAt();
                }
                Date startDate = DateUtils.stringToDate(startDateStr, yyyyMMddValue);
                Date addDayDate = DateUtils.addDay(startDate, days);
                if (startDate.compareTo(endDate) > 0) {
                    log.warn("historyFileGwTransferJob起始时间比结束时间大");
                    return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                }
                if (DateUtil.compare(addDayDate, endDate) >= 0) {
                    dateNodeList.add(DateNode.builder().begin(startDate).end(endDate).build());
                    // 设置起始时间
                    redisClient.getRedisOps().opsForValue().set(redisBankKey, DateUtils.dateToString(endDate, yyyyMMddValue));
                } else {
                    dateNodeList.add(DateNode.builder().begin(startDate).end(addDayDate).build());
                    // 设置起始时间
                    redisClient.getRedisOps().opsForValue().set(redisBankKey, DateUtils.dateToString(addDayDate, yyyyMMddValue));
                }
                // 判空
                if (StringUtils.isNotBlank(historyCertExcBo.getLoanInterfaceId()) && StringUtils.isNotBlank(historyCertExcBo.getLoanTriggerId())) {
                    filegwFeignClient.historyDaysTransfer(HistoryDaysTransferReq.builder().interfaceId(historyCertExcBo.getLoanInterfaceId()).triggerId(historyCertExcBo.getLoanTriggerId()).historyDayRanges(dateNodeList).build());
                }

                if (StringUtils.isNotBlank(historyCertExcBo.getCompensationInterfaceId()) && StringUtils.isNotBlank(historyCertExcBo.getCompensationTriggerId())) {
                    filegwFeignClient.historyDaysTransfer(HistoryDaysTransferReq.builder().interfaceId(historyCertExcBo.getCompensationInterfaceId()).triggerId(historyCertExcBo.getCompensationTriggerId()).historyDayRanges(dateNodeList).build());
                }

                if (StringUtils.isNotBlank(historyCertExcBo.getSettleInterfaceId()) && StringUtils.isNotBlank(historyCertExcBo.getSettleTriggerId())) {
                    filegwFeignClient.historyDaysTransfer(HistoryDaysTransferReq.builder().interfaceId(historyCertExcBo.getSettleInterfaceId()).triggerId(historyCertExcBo.getSettleTriggerId()).historyDayRanges(dateNodeList).build());
                }
            } else {
                log.warn("historyFileGwTransferJob历史放款&代偿凭证处理job执行时间不能大于15天");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
        } catch (Exception e) {
            log.warn("historyFileGwTransferJob job executes error: ", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}


