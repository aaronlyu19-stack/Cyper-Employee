package cn.caijiajia.fundcore.job.certificate;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.certificate.service.FundCertificateResultFileTransferService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Map;

/**
 * 放款/代偿/结清证明文件转存任务
 * @author bazhandao
 * @date 2023-06-02
 */
@Slf4j
@JobInfo(jobName = "fundCertificateResultFileTransferJob")
public class FundCertificateResultFileTransferJob  extends JobExecutor {

    @Resource
    private Configs configs;

    @Resource
    private FundCertificateResultFileTransferService fundCertificateResultFileTransferService;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("凭证证明转存任务执行,externalData={}", externalData);
            Map<String, Object> confMap = configs.getCertificateApplyFileConf();
            if (StringUtils.isBlank(externalData)) {
                // 处理近3天的结果
                String startDate = LocalDate.now().minusDays(2).toString().replace("-", "");
                String endDate = LocalDate.now().toString().replace("-", "");
                for (String bank : confMap.keySet()) {
                    DbKeyThreadlocalStore.setBankThreadLocal(bank);
                    log.info("凭证证明转存任务,bank={},startDate={},endDate={}", bank, startDate, endDate);
                    fundCertificateResultFileTransferService.doTransfer(bank, startDate, endDate);
                }
            } else {
                String[] arr = externalData.split(",");
                String bank = arr[0];
                if (confMap.containsKey(bank)) {
                    DbKeyThreadlocalStore.setBankThreadLocal(bank);
                    LocalDate startDate = LocalDate.parse(arr[1]);
                    LocalDate endDate = LocalDate.parse(arr[2]);
                    log.info("凭证证明转存任务,bank={},startDate={},endDate={}", bank, startDate, endDate);
                    fundCertificateResultFileTransferService.doTransfer(bank, startDate.toString().replace("-", ""), endDate.toString().replace("-", ""));
                } else {
                    log.warn("不支持的银行编码,bank={}", externalData);
                }
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请证明转存失败,data={}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
