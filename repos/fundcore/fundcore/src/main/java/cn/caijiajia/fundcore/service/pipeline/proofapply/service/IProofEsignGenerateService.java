package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;

public interface IProofEsignGenerateService {

    BatchCreateSnapshotRequest buildSnapshotRequest(CertApplyGwTransBo certApplyGwTransBo, ProcessContext processContext);
}
