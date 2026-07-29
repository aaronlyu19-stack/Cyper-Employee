package cn.caijiajia.fundcore.service.pipeline.proofapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.CertApplyProofFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @ClassName ProofApplyGetCertPathProcess
 * @Description 证明查询下载
 * @Author wangweiye
 * @Date 2023/6/15 20:32
 * @Version 1.0
 **/
public class ProofApplyGetCertPathProcess extends AutoNameProcess<CertApplyGwTransBo> {

    @Autowired
    CertApplyProofFactory certApplyProofFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<CertApplyGwTransBo> processContext, CertApplyGwTransBo bo) {
        //判断是否需要查询
        if(StringUtils.isNotEmpty(bo.getCertApplyResult().getQueryNo())){
            CertApplyResult queueResult = certApplyProofFactory.getCertQueueResult(bo);
            if(queueResult != null && StatusEnum.SUCCESS.equals(queueResult.getStatus()) && StringUtils.isEmpty(queueResult.getDownloadNo())){
                bo.setCertApplyResult(queueResult);
                return next();
            }
            bo.getCertApplyResult().setDownloadNo(queueResult.getDownloadNo());
        }
        if( StringUtils.isNotEmpty(bo.getCertApplyResult().getDownloadNo())){
            CertApplyResult downloadResult = certApplyProofFactory.getCertDownloadResult(bo);
            if(downloadResult != null && StatusEnum.SUCCESS.equals(downloadResult.getStatus())){
                downloadResult.setDownloadNo(bo.getCertApplyResult().getDownloadNo());
                bo.setCertApplyResult(downloadResult);
                return next();
            }
        }
        return pause();
    }
}
