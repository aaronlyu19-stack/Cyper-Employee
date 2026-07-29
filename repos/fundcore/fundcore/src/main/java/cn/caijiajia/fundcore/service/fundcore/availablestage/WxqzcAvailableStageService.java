package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.lend.FundLendParamResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@SupportBank(value = BankEnum.WXQZC)
public class WxqzcAvailableStageService implements IAvailableStageService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CommonAvailableStageService commonAvailableStageService;

    @Override
    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq req) {
        if (req == null || StringUtils.isEmpty(req.getUid())) {
            return null;
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid())
                .bank(req.getBank())
                .assetId(req.getAssetId())
                .build());
        if (creditInfo == null) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put(GwParamKeyConstant.UID, req.getUid());
        List<GetAvailableStagesResp> getAvailableStagesResps = getResp(req.getBank(), dataJson, TransCodeEnum.LEND_PARAM_QUERY);
        return commonAvailableStageService.getAvailableStageByFundAndConfigMixed(getAvailableStagesResps, req.getBank(), req.getAssetId());
    }

    private List<GetAvailableStagesResp> getResp(String bank, JSONObject data, TransCodeEnum transCodeEnum) {
        FundLendParamResp lendParamResp = fundGatewayAdaptor.sendMsg(bank, transCodeEnum,
                JSONObject.toJSONString(data), FundLendParamResp.class);
        if (lendParamResp == null || !StatusEnum.SUCCESS.equals(lendParamResp.getStatus())) {
            return null;
        }
        return lendParamResp.getAvailableStagesRespList();
    }
}
