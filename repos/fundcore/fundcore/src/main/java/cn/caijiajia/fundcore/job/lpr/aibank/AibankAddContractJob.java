package cn.caijiajia.fundcore.job.lpr.aibank;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.AibankContractUploadService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 百信补传协议专用job
 *
 * @author zhangyusong
 * @date 2019-11-28
 */
@JobInfo(jobName = "aibankAddContractJob")
@Slf4j
public class AibankAddContractJob extends FundcoreJobExecutor {

    @Autowired
    private AibankContractUploadService aibankContractUploadService;

    /**
     * @param externalData
     */
    @Override
    protected void executeInternal(String externalData) {

        if (StringUtils.isNotBlank(externalData)){
            int idx = externalData.indexOf(",");
            if (idx >= 0){
                String actionFlag = externalData.substring(0, idx);
                List<String> orderNos = Arrays.asList(externalData.substring(idx + 1).split(","));
                if ("RETRANSFER".equals(actionFlag)){
                    // 生成协议并上传
                    orderNos.forEach(aibankContractUploadService::generatedContractAndTransfer);

                }else if ("REUPLOAD".equals(actionFlag)){
                    // 上传已经生成的协议
                    orderNos.forEach(aibankContractUploadService::reUpLoadContract);

                }else {
                    log.warn("参数有误--请确认具体的操作类型");
                }
            }else {
                log.warn("参数有误");
            }
        }
    }
}
