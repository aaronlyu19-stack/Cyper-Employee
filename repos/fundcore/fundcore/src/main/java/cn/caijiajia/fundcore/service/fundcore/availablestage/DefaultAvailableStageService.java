package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.lend.FundLendParamResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DefaultAvailableStageService implements IAvailableStageService {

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

        // 先调用资方，查询支持的期数
        List<GetAvailableStagesResp> availableStagesRespList = getResp(req);
        if (availableStagesRespList != null && availableStagesRespList.size() > 0) {
            return commonAvailableStageService.getAvailableStageByFundAndConfigMixed(availableStagesRespList, req.getBank(), req.getAssetId());
        }
        // 如果资方没返回，查询资金配置中心
        return commonAvailableStageService.getAvailableStagesRespFromFundConfig(req.getBank(), req.getAssetId());
    }

    private List<GetAvailableStagesResp> getResp(GetAvailableStagesReq req) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid())
                .bank(req.getBank())
                .assetId(req.getAssetId())
                .build());
        if (creditInfo == null || !StatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return null;
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put(GwParamKeyConstant.UID, req.getUid());
        if(fundGatewayAdaptor.getFundGwConfigByKey(req.getBank(), TransCodeEnum.LEND_PARAM_QUERY) == null){
            return null;
        }

        FundLendParamResp lendParamResp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.LEND_PARAM_QUERY,
                JSONObject.toJSONString(dataJson), FundLendParamResp.class);
        if (lendParamResp == null || !StatusEnum.SUCCESS.equals(lendParamResp.getStatus())) {
            return null;
        }
        return lendParamResp.getAvailableStagesRespList();
    }
}
