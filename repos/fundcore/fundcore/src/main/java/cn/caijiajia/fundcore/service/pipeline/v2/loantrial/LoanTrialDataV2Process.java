package cn.caijiajia.fundcore.service.pipeline.v2.loantrial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * loan试算取数
 *
 * Created by huangshimin on 2019-06-25.
 */
@Slf4j
@Service
public class LoanTrialDataV2Process extends AutoNameProcess<LendTransBo> {

    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            JSONObject dataJson = quotaHandleService.loanTrial(lendTransBo);
            if (dataJson == null || CollectionUtils.isEmpty(dataJson.getJSONArray("trialPlans"))) {
                return createPausedProcessResult("loan试算取数失败");
            }
            if (lendTransBo.getLoanTrialParams() != null) {
                lendTransBo.getLoanTrialParams().putAll(dataJson);
            } else {
                lendTransBo.setLoanTrialParams(dataJson);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("loan试算取数失败", e);
            return createPausedProcessResult("loan试算取数失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
