package cn.caijiajia.fundcore.service.pipeline.certapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;

/**
 * TODO
 *
 * @author wanweiying
 * @className ICertEsignGenerateService
 * @date 2025/9/11 19:38
 */
public interface ICertEsignGenerateService {

    BatchCreateSnapshotRequest buildSnapshotRequest(FundCertApplyBo fundCertApplyBo, ProcessContext processContext);
}
