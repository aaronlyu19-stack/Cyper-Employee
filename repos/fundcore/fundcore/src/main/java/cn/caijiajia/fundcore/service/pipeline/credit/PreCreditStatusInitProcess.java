package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 授信状态初始化流程
 *
 * @author liuchenglong
 * @date 2021/07/29/5:37 下午
 */
@Slf4j
@Component
public class PreCreditStatusInitProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("开始执行授信状态初始化流程, 原有参数, uid:{}, bank:{}, bizSupport:{}, curStage:{}",
                lendTransBo.getUid(), lendTransBo.getBank(), lendTransBo.getBizSupport(), lendTransBo.getCurStage());
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        lendTransBo.setCurStage(BizStageEnum.CREDIT);
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            //设置协议传输节点，衔接标准协议流程
            processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
            processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }
        log.info("授信状态初始化流程执行结束, 现有参数, uid:{}, bank:{}, bizSupport:{}, curStage:{}",
                lendTransBo.getUid(), lendTransBo.getBank(), lendTransBo.getBizSupport(), lendTransBo.getCurStage());
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }
}
