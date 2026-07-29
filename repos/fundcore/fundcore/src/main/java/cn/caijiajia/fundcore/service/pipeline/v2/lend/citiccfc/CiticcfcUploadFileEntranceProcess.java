package cn.caijiajia.fundcore.service.pipeline.v2.lend.citiccfc;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CiticcfcUploadFileEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            //设置协议传输节点，衔接标准协议流程
            lendTransBo.setBizSupport(BizSupportEnum.LEND);
            processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
            processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }

        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}