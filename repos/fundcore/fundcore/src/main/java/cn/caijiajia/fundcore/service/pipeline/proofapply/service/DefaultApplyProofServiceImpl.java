package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName DefaultApplyProofService
 * @Author wangweiye
 * @Date 2023/6/14 16:01
 * @Version 1.0
 **/
@Service
public class DefaultApplyProofServiceImpl implements CertApplyProofService {

    @Autowired
    ProofApplyCertService proofApplyCertService;

    @Autowired
    ValidationLogService validationLogService;

    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;


    @Override
    public CertApplyResult getApplyResults(CertApplyGwTransBo bo) {
        JSONObject data = setDate(bo);
        CertApplyResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), proofApplyCertService.getQueryTransCodeEnum(bo), data.toJSONString(), CertApplyResult.class);
        return result;
    }

    @Override
    public CertApplyResult getApplyDownload(CertApplyGwTransBo bo) {
        JSONObject data = setDate(bo);
        CertApplyResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.PROOF_DOWNLOAD_APPLY, data.toJSONString(), CertApplyResult.class);
        return result;
    }

    public JSONObject setDate(CertApplyGwTransBo bo) {
        bo.getData().put("certApplyResult", bo.getCertApplyResult());
        return bo.getData();
    }
}
