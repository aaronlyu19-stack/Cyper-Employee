package cn.caijiajia.fundcore.service.pipeline.proofapply.interfac;

import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;

/**
 * @author liuhai
 * @Date : 2023/12/13
 */
public interface IProofDownServer {
    FileGwTransferResp downLoadProof(CertApplyGwTransBo bo);
}
