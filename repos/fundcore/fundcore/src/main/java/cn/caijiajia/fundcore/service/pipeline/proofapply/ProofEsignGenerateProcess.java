package cn.caijiajia.fundcore.service.pipeline.proofapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotResp;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.CommonProofEsignGenerateService;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.IProofEsignGenerateService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 根据协议模板和参数生成协议
 */
@Slf4j
@Component
public class ProofEsignGenerateProcess extends AutoNameProcess<CertApplyGwTransBo> {

    @Autowired
    private List<IProofEsignGenerateService> services;

    @Autowired
    private CommonProofEsignGenerateService commonProofEsignGenerateService;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    private static final List<Integer> SUCCESS_CODE = Lists.newArrayList(100,200);

    @Override
    protected ProcessResult doProcess(ProcessContext<CertApplyGwTransBo> processContext, CertApplyGwTransBo certApplyGwTransBo) {
        log.info("ProofEsignGenerateProcess协议生成请求开始处理,{}", JSONObject.toJSONString(certApplyGwTransBo));
        try{
            BatchCreateSnapshotRequest batchCreateSnapshotRequest = ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(certApplyGwTransBo.getBank()), commonProofEsignGenerateService).buildSnapshotRequest(certApplyGwTransBo, processContext);
            log.info("ProofEsignGenerateProcess协议生成请求开始处理：{}",new Object[]{JSONObject.toJSONString(batchCreateSnapshotRequest)});
            List<BatchCreateSnapshotResp> batchCreateSnapshotResps = esignFeignDelegator.batchCreateSnapshot(batchCreateSnapshotRequest);
            if(CollectionUtils.isNotEmpty(batchCreateSnapshotResps)){
                BatchCreateSnapshotResp snapshotResp = batchCreateSnapshotResps.get(0);
                if(snapshotResp != null && SUCCESS_CODE.contains(snapshotResp.getResCode())){
                    JSONObject data = certApplyGwTransBo.getData();
                    data.put("contractResultMap", JSON.toJSONString(this.convertCertApplyResult(snapshotResp)));
                    log.info("ProofEsignGenerateProcess协议生成请求成功,{}", JSONObject.toJSONString(batchCreateSnapshotResps));
                    return next();
                }
            }
        }catch (Exception e){
            log.warn("ProofEsignGenerateProcess协议生成请求处理异常,{}", e);
        }
        return createPausedProcessResult("ProofEsignGenerateProcess协议生成重新发起申请", true);
    }

    private Map<String,Object> convertCertApplyResult(BatchCreateSnapshotResp snapshotResp){
        Map<String,Object> contractMap = new HashMap<>();
        contractMap.put("bucketName",snapshotResp.getBucketName());
        contractMap.put("contractPath",snapshotResp.getContractPath());
        contractMap.put("templateCode",snapshotResp.getTemplateCode());
        return contractMap;
    }


}
