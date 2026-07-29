package cn.caijiajia.fundcore.job.certificate;

import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.job.certificate.service.FundCertificateService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 放款/代偿/结清证明任务
 * @author bazhandao
 * @date 2023-06-02
 */
@Slf4j
@JobInfo(jobName = "certificateFundJob")
public class FundCertificateJob extends JobExecutor {

    /**
     * 补历史凭证缓存的日期
     */
    private static final String CERT_HIS_DATE_KEY_PREFIX = "fundcore:certificate:history-date:";

    @Resource
    private RedisSerivce redisSerivce;

    /**
     * 执行任务
     * @author bazhandao
     * @date 2023-06-02
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            // 初始化起始日期
            if (externalData.startsWith("INIT_DATE_")) {
                log.info("设置亿联历史凭证起始日期:data={}", externalData);
                // 通过任务设置初始日期
                String [] arr = externalData.split(",");
                String bank = arr[0].replaceFirst("INIT_DATE_", "");
                String startDate = arr[1];
                String key = CERT_HIS_DATE_KEY_PREFIX + bank;
                redisSerivce.set(key, startDate, 30, TimeUnit.DAYS);
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            // 补凭证trigger
            boolean isHis = externalData.startsWith("HIS_");
            if (isHis) {
                log.info("补历史凭证任务执行,externalData={}", externalData);
                externalData = externalData.replaceFirst("HIS_", "");
                FundCertificateDto tmpDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundCertificateDto.class);
                String bank = tmpDto.getBank();
                String startStr = redisSerivce.get(CERT_HIS_DATE_KEY_PREFIX + bank);
                if (StringUtils.isBlank(startStr)) {
                    log.warn("补历史凭证任务不执行,无起始日期!,externalData={}", externalData);
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
                }
                LocalDate startDate = LocalDate.parse(startStr);
                LocalDate endDate = startDate.plusDays(0);
                tmpDto.setStartDate(startDate.toString());
                tmpDto.setEndDate(endDate.toString());
                tmpDto.setOnLending(true);
                tmpDto.setOnSubstitute(true);
                tmpDto.setOnSettle(true);
                tmpDto.setDateFlag("YES");
                externalData = JSONObject.toJSONString(tmpDto);
            }
            FundCertificateDto certificateDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundCertificateDto.class);
            log.info("CertificateFundJob-externalData={}", JSONObject.toJSON(certificateDto));
            if (StringUtils.isBlank(certificateDto.getBank())) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            DbKeyThreadlocalStore.setBankThreadLocal(certificateDto.getBank());
            FundCertificateService certificateService = getProcessService(certificateDto.getBank());
            // 放款
            doOnLendExecute(externalData, certificateService);
            // 结清
            doOnSettleExecute(externalData, certificateService);
            // 代偿
            doOnSubstituteExecute(externalData, certificateService);
            if (isHis) {
                String key = CERT_HIS_DATE_KEY_PREFIX + certificateDto.getBank();
                redisSerivce.set(key, DateUtils.dateToString(certificateDto.getEndDate(), "yyyy-MM-dd"), 30, TimeUnit.DAYS);
                log.info("补历史凭证执行完成,bank={},endDate={}", certificateDto.getBank(), DateUtils.dateToString(certificateDto.getEndDate(), "yyyy-MM-dd"));
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请证明失败!", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void doOnLendExecute(String externalData, FundCertificateService certificateService) {
        FundCertificateDto certificateDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundCertificateDto.class);
        if (certificateDto.isOnLending()) {
            certificateDto.setOnSettle(false);
            certificateDto.setOnSubstitute(false);
            log.info("放款凭证申请,dto={}", JSONObject.toJSONString(certificateDto));
            certificateService.execute(certificateDto);
        }
    }

    private void doOnSubstituteExecute(String externalData, FundCertificateService certificateService) {
        FundCertificateDto certificateDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundCertificateDto.class);
        if (certificateDto.isOnSubstitute()) {
            certificateDto.setOnSettle(false);
            certificateDto.setOnLending(false);
            log.info("代偿凭证申请,dto={}", JSONObject.toJSONString(certificateDto));
            certificateService.execute(certificateDto);
        }
    }

    private void doOnSettleExecute(String externalData, FundCertificateService certificateService) {
        FundCertificateDto certificateDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundCertificateDto.class);
        if (certificateDto.isOnSettle()) {
            certificateDto.setOnSubstitute(false);
            certificateDto.setOnLending(false);
            log.info("结清凭证申请,dto={}", JSONObject.toJSONString(certificateDto));
            certificateService.execute(certificateDto);
        }
    }

    /**
     * 根据银行编码获取对应的处理Service
     * @author bazhandao
     * @date 2023-06-02
     * @param bank
     * @return
     */
    private FundCertificateService getProcessService(String bank) {
        Map<String, FundCertificateService> map = SpringApplicationContextManager.getApplicationContext().getBeansOfType(FundCertificateService.class);
        for (FundCertificateService certificateService : map.values()) {
            if (certificateService.isSupport(bank)) {
                log.info("凭证申请处理,bank={},处理bean={}", bank, certificateService.getClass().getName());
                return certificateService;
            }
        }
        throw new RuntimeException("凭证申请任务失败,未找到合适的处理bean,bank=" + bank);
    }



}
