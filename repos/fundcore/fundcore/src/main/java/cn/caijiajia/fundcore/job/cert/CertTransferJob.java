package cn.caijiajia.fundcore.job.cert;

import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.CertDealFactory;
import cn.caijiajia.fundcore.service.certdeal.CertDealService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.compensationCert
 * @BelongsProject: fundcore
 * @Description：放款&代偿凭证处理job
 * @date 3/22/23 1:43 PM
 * @Version 1.0
 */
@Slf4j
@JobInfo(jobName = "certTransferJob")
public class CertTransferJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private CertDealFactory certDealFactory;

    /**
     * @param externalData
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("放款&代偿凭证处理job外部参数:{}", externalData);
            if (StringUtils.isBlank(externalData)) {
                log.warn("放款&代偿凭证处理job执行外部参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            // 获取执行参数
            CertExternalData certExternalData = configs.getCertExternalDataMap().get(externalData);

            // 根据资方bank获取对应文件处理实现
            CertDealService certDealService = certDealFactory.getHandlerService(externalData);

            // 文件获取转存
            certDealService.transferFile(certExternalData);
        } catch (Exception e) {
            log.error("CompensationCertJob job executes error: ", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
