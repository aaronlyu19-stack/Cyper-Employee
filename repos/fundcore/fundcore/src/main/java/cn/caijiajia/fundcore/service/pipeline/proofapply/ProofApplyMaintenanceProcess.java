package cn.caijiajia.fundcore.service.pipeline.proofapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.proofapply.interfac.IProofDownServer;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

/**
 * @ClassName ProofApplyMaintenanceProcess
 * @Description 维护证明信
 * @Author wangweiye
 * @Date 2023/6/15 20:32
 * @Version 1.0
 * TODO ProofApplySuccessProcess
 **/
public class ProofApplyMaintenanceProcess extends AutoNameProcess<CertApplyGwTransBo> {

    @Autowired
    ProofApplyCertService proofApplyCertService;

    @Autowired
    private List<IProofDownServer>  iProofDownServers;

    @Override
    protected ProcessResult doProcess(ProcessContext<CertApplyGwTransBo> processContext, CertApplyGwTransBo bo) {
        IProofDownServer service = ServiceSupportUtils.getAnalysisService(iProofDownServers, BankEnum.valueOf(bo.getBank()), null);
        if (service != null) {
            FileGwTransferResp fileGwTransferResp= service.downLoadProof(bo);
            if(fileGwTransferResp!=null && "2000".equals(fileGwTransferResp.getCode())){
                bo.getCertApplyResult().setTargetPath(fileGwTransferResp.getDstPath());
                proofApplyCertService.setSettleCert(bo);
                return next();
            }else{
                return pause();
            }
        }
        proofApplyCertService.setSettleCert(bo);
        return next();
    }
}
