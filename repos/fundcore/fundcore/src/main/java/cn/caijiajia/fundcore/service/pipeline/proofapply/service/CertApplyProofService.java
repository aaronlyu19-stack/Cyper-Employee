package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;

/**
 * @ClassName CertApplyProofService
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/14 16:03
 * @Version 1.0
 **/
public interface CertApplyProofService {

    CertApplyResult getApplyResults(CertApplyGwTransBo bo);

    CertApplyResult getApplyDownload(CertApplyGwTransBo bo);
}
