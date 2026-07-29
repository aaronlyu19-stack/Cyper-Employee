package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialCacheService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CommonMultiContractUrlService implements MultiContractUrlService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LendTrialCacheService lendTrialCacheService;
    @Autowired
    private Configs config;

    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getUid())) {
            return null;
        }
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(contractReq.getUid())
                .bank(contractReq.getBankEnum())
                // 目前默认bank
                .assetId(contractReq.getBankEnum())
                .build());
        List<String> noNeedCheckCreditInfoBanks = config.getBankAssetidList().get("noNeedCheckCreditInfo");
        // 预借款 需要在没有授信记录情况下 也要查询资方协议模版
        if (creditInfo == null && !noNeedCheckCreditInfoBanks.contains(contractReq.getBankEnum())) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        if (creditInfo != null) {
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
            dataJson.put("creditNo", creditInfo.getCreditNo());
            dataJson.put("certNo", creditInfo.getCertNo());
            dataJson.put("creditInfo", creditInfo);
        }
        if (config.getLendTrialNoRequiredBanks().contains(contractReq.getBankEnum())) {
            String loanTrialNo = lendTrialCacheService.getCachedLoanTrialNo(contractReq.getBankEnum(), contractReq.getUid());
            if (StringUtils.isNotBlank(loanTrialNo)) {
                dataJson.put("loanTrialNo", loanTrialNo);
            }
        }
        dataJson.put("protocolType", contractReq.getContractType());
        dataJson.put("uid", contractReq.getUid());
        dataJson.put("contractReq", contractReq);
        return getResp(contractReq.getBankEnum(), dataJson, TransCodeEnum.PROTOCOL_TEMP);
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getOrderNo())) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractReq.getOrderNo());
        if (stageOrder == null) {
            return null;
        }
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId())
                .build());
        if (creditInfo == null) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("transSerial", stageOrder.getTransSerial());
        dataJson.put("bizSerial", stageOrder.getBizSerial());
        dataJson.put("stageOrderNo", stageOrder.getStageOrderNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("creditNo", creditInfo.getCreditNo());
        dataJson.put("protocolType", contractReq.getContractType());
        dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put(GwParamKeyConstant.UID, stageOrder.getUid());

        return getResp(contractReq.getBankEnum(),dataJson,TransCodeEnum.CONTRACT_URL);
    }

    private ListContractUrlResp getResp(String bank,JSONObject data,TransCodeEnum transCodeEnum) {
        ListContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(bank, transCodeEnum,
                JSONObject.toJSONString(data), ListContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }
        return contractUrlResp;
    }
}
