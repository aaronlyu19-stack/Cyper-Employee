package cn.caijiajia.fundcore.job.file.zbbank;

import cn.caijiajia.fundcore.bo.fundgw.ZBBankPayReconFileResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * TODO
 *
 * @author wanweiying
 * @className ZbBankPayReconFileDownloadJob
 * @date 2025/3/7 17:46
 */
@Slf4j
@JobInfo(jobName = "ZbBankPayReconFileDownloadJob")
@Service
public class ZbBankPayReconFileDownloadJob extends JobExecutor {

    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("众邦银行扣款对账文件下载处理job外部参数:{}", externalData);
            //申请时间没传取昨天
            String dateString;
            if (StringUtils.isNotBlank(externalData)) {
                dateString = externalData;
            } else {
                dateString = DateUtils.dateToString(DateTime.now().plusDays(-1).toDate(), DateStyle.YYYYMMDD);
            }
            // 查询脚本所需参数
            JSONObject queryDataJson = new JSONObject();
            queryDataJson.put(GwParamKeyConstant.APPLY_DATE, dateString);
            ZBBankPayReconFileResult zbBankReconFileQueryResult =
                    fundGatewayAdaptor.sendMsg(
                            BankEnum.ZBBANK.name(),
                            TransCodeEnum.PAY_RECON_FILE_APPLY,
                            JSONObject.toJSONString(queryDataJson),
                            ZBBankPayReconFileResult.class
                    );

            if (Objects.isNull(zbBankReconFileQueryResult)
                    || !StatusEnum.SUCCESS.equals(zbBankReconFileQueryResult.getStatus())
                    || StringUtils.isBlank(zbBankReconFileQueryResult.getFileId())) {
                log.warn("ZbBankPayReconFileDownloadJob job queryError dateString：{}, result:{}",
                        dateString, zbBankReconFileQueryResult);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            // 下载脚本所需参数
            JSONObject downloadDataJson = new JSONObject();
            downloadDataJson.put("fileId", zbBankReconFileQueryResult.getFileId());
            downloadDataJson.put(GwParamKeyConstant.APPLY_DATE, dateString);
            ZBBankPayReconFileResult zbBankPayReconFileDownloadResult =
                    fundGatewayAdaptor.sendMsg(
                            BankEnum.ZBBANK.name(),
                            TransCodeEnum.PAY_RECON_FILE_DOWNLOAD,
                            JSONObject.toJSONString(downloadDataJson),
                            ZBBankPayReconFileResult.class
                    );
            if (Objects.isNull(zbBankPayReconFileDownloadResult)
                    || !StatusEnum.SUCCESS.equals(zbBankPayReconFileDownloadResult.getStatus())) {
                log.warn("ZbBankPayReconFileDownloadJob job downloadError dateString：{}, result:{}",
                        dateString, zbBankPayReconFileDownloadResult);
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
        }catch (Exception e){
            log.warn("ZbBankPayReconFileDownloadJob job exec: ", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
