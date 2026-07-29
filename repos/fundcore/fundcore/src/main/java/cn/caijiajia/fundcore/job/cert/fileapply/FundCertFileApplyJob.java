package cn.caijiajia.fundcore.job.cert.fileapply;

import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyDto;
import cn.caijiajia.fundcore.job.cert.fileapply.service.FundCertFileApplyService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 凭证文件申请任务
 *
 * @author wanweiying
 * @className FundCertFileApplyJob
 * @date 2025/10/23 11:23
 */
@Slf4j
@JobInfo(jobName = "FundCertFileApplyJob")
public class FundCertFileApplyJob extends JobExecutor {

    @Autowired
    private List<FundCertFileApplyService> fundCertFileApplyServices;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("FundCertFileApplyJob start externalData={}", externalData);
            FundCertFileApplyDto fundCertFileApplyDto = JSONObject.parseObject(externalData, FundCertFileApplyDto.class);
            if (Objects.isNull(fundCertFileApplyDto) || StringUtils.isBlank(fundCertFileApplyDto.getBank())){
                return JobResult.success();
            }
            DbKeyThreadlocalStore.setBankThreadLocal(fundCertFileApplyDto.getBank());
            FundCertFileApplyService fundCertFileApplyService = ServiceSupportUtils
                    .getAnalysisService(fundCertFileApplyServices, BankEnum.valueOf(fundCertFileApplyDto.getBank()));
            fundCertFileApplyService.execute(fundCertFileApplyDto);
            return JobResult.success();
        }catch (Exception e){
            log.warn("FundCertFileApplyJob exception", e);
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return JobResult.success();
    }
}
