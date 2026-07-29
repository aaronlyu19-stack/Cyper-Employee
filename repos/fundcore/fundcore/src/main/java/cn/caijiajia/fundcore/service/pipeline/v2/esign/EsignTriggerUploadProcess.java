package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferAssembleService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.enums.TransCodeEnum.CREDIT_APPLY;

@Slf4j
@Service
public class EsignTriggerUploadProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ESignTransferAssembleService eSignTransferAssembleService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            FileTransferNode transferNode = eSignTransferAssembleService.transfer(
                    lendTransBo, context.getFacts().get(CREDIT_APPLY.getObtainDataTemp()));
            FileTransferBo fileTransferBo = FileTransferBo.builder().bank(bank).first(transferNode).build();
            lendTransBo.setFileTransferBo(fileTransferBo);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("Esign触发合同传输失败", e);
            return createPausedProcessResult("Esign触发合同传输失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
