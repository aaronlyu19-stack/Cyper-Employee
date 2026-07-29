package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.infoupload.build.FundStandardFileGwTransferReqBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FundStandardFileUrlProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundStandardFileGwTransferReqBuilder fileGwTransferReqBuilder;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_UPLOAD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        //移除文件和影像文件上传标识
        processContext.addFact(DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD, YesNoEnum.NO.name());
        processContext.addFact(DecisionInputConstant.ID_IMAGE_NEED_FOR_UPLOAD, YesNoEnum.NO.name());
        try {
            fileGwTransferReqBuilder.buildFileTransferReq(lendTransBo, processContext.getFacts());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件传输异常", e);
            return createPausedProcessResult("文件传输异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
