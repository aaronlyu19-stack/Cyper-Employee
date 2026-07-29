package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotResp;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.CommonCertEsignGenerateService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.ICerParamGenerateService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.ICertEsignGenerateService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.DefaultCerParamGenerateService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  凭证申请前，升成协议
 *  @auth  ：majc
 *  @date  ：2025/3/10
 **/
@Slf4j
public class FundStandCertEsignGenerateProcess extends AbstractStandCertApplyProcess {
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private CommonCertEsignGenerateService commonCertEsignGenerateService;
    @Autowired
    private List<ICertEsignGenerateService> services;
    @Autowired
    private List<ICerParamGenerateService> cerParamServices;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private Configs configs;
    @Autowired
    private ContractSystemService contractSystemService;
    @Autowired
    private DefaultCerParamGenerateService defaultCerParamGenerateService;
    private static final List<Integer> SUCCESS_CODE = Lists.newArrayList(100, 200);
    private static final String IS_NEW_CERT_CREATE = "IS_NEW_CERT_CREATE";

    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo fundCertApplyBo) {
        log.info("FundStandCertEsignGenerateProcess,协议生成请求开始处理,{}", JSONObject.toJSONString(fundCertApplyBo));
        try {
            // 新凭证生成接口
            if (configs.getBankAssetidList() != null
                    && configs.getBankAssetidList().containsKey(IS_NEW_CERT_CREATE)
                    && configs.getBankAssetidList().get(IS_NEW_CERT_CREATE).contains(fundCertApplyBo.getBank())) {
                doNewCertGenerate(fundCertApplyBo);
                return next();
            }
            BatchCreateSnapshotRequest batchCreateSnapshotRequest =
                    ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(fundCertApplyBo.getBank()), commonCertEsignGenerateService).buildSnapshotRequest(fundCertApplyBo, processContext);
            log.info("ProofEsignGenerateProcess协议生成请求开始处理：{}", JSONObject.toJSONString(batchCreateSnapshotRequest));
            List<BatchCreateSnapshotResp> batchCreateSnapshotResps = esignFeignDelegator.batchCreateSnapshot(batchCreateSnapshotRequest);
            if (CollectionUtils.isNotEmpty(batchCreateSnapshotResps)) {
                BatchCreateSnapshotResp snapshotResp = batchCreateSnapshotResps.get(0);
                log.info("FundStandCertEsignGenerateProcess,协议生成请求成功,{}", JSONObject.toJSONString(batchCreateSnapshotResps));
                if (snapshotResp != null && SUCCESS_CODE.contains(snapshotResp.getResCode())) {
                    JSONObject data = fundCertApplyBo.getFundGwRequest();
                    data.put("contractResultMap", JSON.toJSONString(this.convertCertApplyResult(snapshotResp)));
                    return next();
                }
            }
        } catch (Exception e) {
            log.warn("ProofEsignGenerateProcess协议生成请求处理异常,{}", e.getMessage());
        }
        return createPausedProcessResult("FundStandCertEsignGenerateProcess协议生成重新发起申请", true);
    }

    private Map<String, Object> convertCertApplyResult(BatchCreateSnapshotResp snapshotResp) {
        Map<String, Object> contractMap = new HashMap<>();
        contractMap.put("bucketName", snapshotResp.getBucketName());
        contractMap.put("contractPath", snapshotResp.getContractPath());
        contractMap.put("templateCode", snapshotResp.getTemplateCode());
        return contractMap;
    }

    /**
     * 是否生成新凭证
     *
     * @param fundCertApplyBo fundCertApplyBo
     */
    private void doNewCertGenerate(FundCertApplyBo fundCertApplyBo) {
        LendTransBo lendTransBo = jointLoanService.buildJointLoanCertBo(fundCertApplyBo.getStageOrder(), fundCertApplyBo);
        fundCertApplyBo.setCertTemplateCode(fundCertApplyBo.getTemplateCodeList().get(0));
        BankVoucherCreatedReq req = defaultCerParamGenerateService.buildReqParams(lendTransBo);
        ICerParamGenerateService analysisService = ServiceSupportUtils.getAnalysisService(cerParamServices,
                BankEnum.valueOf(lendTransBo.getBank()), new ICerParamGenerateService() {});
        req = analysisService.buildReqParams(req, lendTransBo);
        ContractCreatedRespV2 contractCreatedRespV2 = contractSystemService.voucherContractCreated(req);
        log.info("联合贷凭证生成响应参数,{}", JSONObject.toJSONString(contractCreatedRespV2));
        if (contractCreatedRespV2 == null || org.apache.commons.collections4.CollectionUtils.isEmpty(contractCreatedRespV2.getSnapshotRespList())) {
            throw new CjjServerException(ErrorResponse.CERT_ISSUE_FAILED_CODE, ErrorResponse.CERT_ISSUE_FAILED_MSG);
        }
    }
}
