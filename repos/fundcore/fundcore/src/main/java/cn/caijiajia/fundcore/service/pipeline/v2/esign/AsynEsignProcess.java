package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.AsynContractBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.stream.Collectors;

public class AsynEsignProcess extends AutoNameProcess<AsynContractBo> {
    @Autowired
    private EsignPushMQProcess esignPushMQProcess;
    @Override
    protected ProcessResult doProcess(ProcessContext<AsynContractBo> processContext, AsynContractBo asynContractBo) {
        asynContractBo.getLendForm().setStageOrderNo(asynContractBo.getBizSerialKey());
        LendTransBo lendTransBo=new LendTransBo();
        lendTransBo.setLendForm(asynContractBo.getLendForm());
        lendTransBo.setESignInterfaceIds(asynContractBo.getContractName().stream().collect(Collectors.toList()));
        return esignPushMQProcess.doProcess(new ProcessContextAdaptor <LendTransBo>(processContext) {
            @Override
            public LendTransBo getRequestParam() {
                return lendTransBo;
            }
        },lendTransBo);
    }

}
