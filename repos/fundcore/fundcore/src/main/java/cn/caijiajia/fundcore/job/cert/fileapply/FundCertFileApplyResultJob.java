package cn.caijiajia.fundcore.job.cert.fileapply;

import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyDto;
import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyResultDto;
import cn.caijiajia.fundcore.job.cert.fileapply.service.FundCertFileApplyResultService;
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
 * 凭证文件申请结果处理任务
 *
 * @author wanweiying
 * @className FundCertFileApplyResultJob
 * @date 2025/10/27 16:06
 */
@Slf4j
@JobInfo(jobName = "FundCertFileApplyResultJob")
public class FundCertFileApplyResultJob extends JobExecutor {

    @Autowired
    private List<FundCertFileApplyResultService> fundCertFileApplyResultServices;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("FundCertFileApplyResultJob start externalData={}", externalData);
            FundCertFileApplyResultDto fundCertFileApplyDto = JSONObject.parseObject(externalData, FundCertFileApplyResultDto.class);
            if (Objects.isNull(fundCertFileApplyDto) || StringUtils.isBlank(fundCertFileApplyDto.getBank())){
                return JobResult.success();
            }
            DbKeyThreadlocalStore.setBankThreadLocal(fundCertFileApplyDto.getBank());
            FundCertFileApplyResultService fundCertFileApplyResultService = ServiceSupportUtils
                    .getAnalysisService(fundCertFileApplyResultServices, BankEnum.valueOf(fundCertFileApplyDto.getBank()));
            fundCertFileApplyResultService.execute(fundCertFileApplyDto);
            return JobResult.success();
        }catch (Exception e){
            log.warn("FundCertFileApplyResultJob exception", e);
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return JobResult.success();
    }
}
