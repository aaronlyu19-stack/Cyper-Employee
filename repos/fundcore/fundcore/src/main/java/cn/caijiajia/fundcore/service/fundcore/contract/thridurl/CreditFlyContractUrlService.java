package cn.caijiajia.fundcore.service.fundcore.contract.thridurl;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SupportBank(value = BankEnum.CREDITFLY)
public class CreditFlyContractUrlService implements IContractUrlService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public String buildContractUrl(ContractReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getKey())) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractReq.getKey());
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
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("certNo",creditInfo.getCertNo());
        dataJson.put("tranNo", stageOrder.getTransSerial());
        dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(contractReq.getBankEnum(), TransCodeEnum.SUPPLE_AUTH_QUERY,
                JSONObject.toJSONString(dataJson), ContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }
        return contractUrlResp.getContractUrl();
    }
}
