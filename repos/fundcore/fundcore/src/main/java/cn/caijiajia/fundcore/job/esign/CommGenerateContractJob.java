package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * for example
 * CZBANK,[{
 *   "bank": "CZBANK","bizSupport": "LEND","creditApplyNo": "CZBANKCEDIT202203200000000015978",
 *   "lendForm": {"annualFeeRate": 23.99,"assetId": "CZBANK_ZHX","comUseType": "1",
 *   "creditCardNo": "6236***21","debitCardNo": "6236***21","stageOrderNo": "CH2022***42"
 *   },
 *   "lendProcess": {
 *     "applyNo": "CZBANKLEND2022032000000000019339",
 *   },
 *   "stageOrderNo": "CH2022***42",
 *   "uid": "ad3df921-6123-4c5c-b843-82eba32682d6"
 * }]
 */
@Slf4j
@JobInfo(jobName = "commGenerateContractJob")
public class CommGenerateContractJob extends FundcoreJobExecutor {

    private final String FIX_GENERATE_CONTRACT = "fundcore_standard_contract_generate";
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    protected void executeInternal(String externalData) {
        try {
            if (StringUtils.isNotBlank(externalData)) {
                List<LendTransBo> lendTransBoList = JSONObject.parseArray(externalData, LendTransBo.class);
                if (lendTransBoList == null || lendTransBoList.isEmpty()) {
                    log.warn("commGenerateContractJob-lendTransBoList is null");
                    return;
                }
                lendTransBoList.stream().forEach(lendTransBo -> generateContract(lendTransBo));
            }
        } catch (Exception e) {
            log.warn("commGenerateContractJob执行异常", e);
        }
    }

    void generateContract(LendTransBo lendTransBo) {
        String bizSerial = String.join("_", "generate_contract", lendTransBo.getStageOrderNo(), String.valueOf(System.currentTimeMillis()));
        lendTransBo.getLendForm().setBizSerial(bizSerial);
        log.info("commGenerateContractJob-lendTransBo=,{}",JSONObject.toJSON(lendTransBo));
        bizFlowFactory.createBizFlow(FIX_GENERATE_CONTRACT, bizSerial, Maps.newHashMap(), lendTransBo);
    }
}
