package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 放款体系化取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 16:41
 * @Version 1.0
 **/
@Slf4j
@Service
public class LendObtainDataV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractTransitService contractTransitService;
    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;
    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;

    /**
     * 放款体系化取数
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            JSONObject dataJson = quotaHandleService.obtainData(lendTransBo);
            if (dataJson == null) {
                return createPausedProcessResult("放款体系化取数失败");
            }
            if (lendTransBo.getDataJson() != null) {
                lendTransBo.getDataJson().putAll(dataJson);
            } else {
                lendTransBo.setDataJson(dataJson);
            }
            fundStandardContractObtainDataService.setLprResult(lendTransBo);

            if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
                //设置协议传输节点，衔接标准协议流程
                context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
                context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
                context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("放款体系化取数失败", e);
            return createPausedProcessResult("放款体系化取数失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
