package cn.caijiajia.fundcore.job.certificate;

import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.job.certificate.service.AbstractFundCertficateService;
import cn.caijiajia.fundcore.job.certificate.service.FundCertificateFileService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.*;

/**
 * 放款/代偿/结清证明回盘文件处理
 * @author bazhandao
 * @date 2023-06-02
 */
@Slf4j
@JobInfo(jobName = "fundCertificateResultProcessJob")
public class FundCertificateResultProcessJob extends JobExecutor {

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isBlank(externalData)) {
                // 参数为空,处理所有文件类型的凭证开具结果
                List<FundCertificateFileService> serviceList = getCertificateService(null);
                for (FundCertificateFileService service : serviceList) {
                    for (String bank : service.getSupportBanks()) {
                        DbKeyThreadlocalStore.setBankThreadLocal(bank);
                        // 处理近3天的结果
                        for (int i = 0; i < 3; i ++) {
                            Date date = DateUtils.parseDate(LocalDate.now().minusDays(i).toString());
                            log.info("放款/代偿/结清证明回盘文件处理,bank={},date={}", bank, date);
                            service.doParse(bank, date, AbstractFundCertficateService.LOAN);
                            service.doParse(bank, date, AbstractFundCertficateService.COMPENSATION);
                            service.doParse(bank, date, AbstractFundCertficateService.SETTLE);
                        }
                    }
                }
            } else {
                // 参数不为空,按入参处理
                String[] arr = externalData.split(",");
                String bank = arr[0];
                LocalDate startDate = LocalDate.parse(arr[1]);
                LocalDate endDate = LocalDate.parse(arr[2]);
                String applyType = arr[3];
                FundCertificateFileService service = getCertificateService(bank).get(0);
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while (!startDate.isAfter(endDate)) {
                    log.info("放款/代偿/结清证明回盘文件处理,bank={},date={}", bank, startDate);
                    service.doParse(bank, DateUtils.parseDate(startDate.toString()), applyType);
                    startDate = startDate.plusDays(1);
                }
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请证明结果失败,data={}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public List<FundCertificateFileService> getCertificateService(String bank) {
        Map<String, FundCertificateFileService> map = SpringApplicationContextManager.getApplicationContext().getBeansOfType(FundCertificateFileService.class);
        if (StringUtils.isBlank(bank)) {
            return new ArrayList<>(map.values());
        }
        for (FundCertificateFileService certificateService : map.values()) {
            if (certificateService.isSupport(bank)) {
                log.info("凭证申请处理,bank={},处理bean={}", bank, certificateService.getClass().getName());
                return Collections.singletonList(certificateService);
            }
        }
        throw new RuntimeException("凭证申请任务失败,未找到合适的处理bean,bank=" + bank);
    }

}
