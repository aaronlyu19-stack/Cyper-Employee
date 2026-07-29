package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.common.ProductRatesInfo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Description: 京东金条期数取值个性化
 * @Author: wuhw
 * @Date: 2022/4/6
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.JDGOLDBAR)
public class JdgoldbarAvailableStageService implements IAvailableStageService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CommonAvailableStageService commonAvailableStageService;

    @Override
    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq req) {
        List<PeriodAmountMapping> periodAmount = configurationService.getPeriodAmount(req.getBank(), req.getAssetId());
        if (CollectionUtils.isEmpty(periodAmount)) {
            return new ArrayList<>();
        }
        if (req == null || StringUtils.isEmpty(req.getUid())) {
            return new ArrayList<>();
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid())
                .bank(req.getBank())
                .assetId(req.getAssetId())
                .build());
        if (creditInfo == null || !StatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return new ArrayList<>();
        }
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(creditInfo.getUid(), creditInfo.getChannel());
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.UID, req.getUid());
        List<GetAvailableStagesResp> availableStagesRespList = getResp(periodAmount, req, dataJson, TransCodeEnum.QUERY_REAL_ACCOUNT);
        return commonAvailableStageService.getAvailableStageByFundAndConfigMixed(availableStagesRespList, req.getBank(), req.getAssetId());
    }

    private List<GetAvailableStagesResp> getResp(List<PeriodAmountMapping> periodAmount, GetAvailableStagesReq req, JSONObject data, TransCodeEnum transCodeEnum) {
        CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(req.getBank(), transCodeEnum,
                JSONObject.toJSONString(data), CreditRealAccountResult.class);
        if (result == null || !StatusEnum.SUCCESS.equals(result.getStatus())) {
            return new ArrayList<>();
        }
        List<GetAvailableStagesResp> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(result.getProductInfo())) {
            return new ArrayList<>();
        }
        ProductRatesInfo productRatesInfo = result.getProductInfo().stream().filter(e -> "等额本金".equals(e.getRepayMethod())).findFirst().orElse(null);
        if (productRatesInfo == null) {
            return new ArrayList<>();
        }
        String[] terms = productRatesInfo.getTermNum().split(",");
        List<String> termList = Arrays.asList(terms);
        int minPeriod = periodAmount.stream().map(PeriodAmountMapping::getPeriod).min(Comparator.comparingInt(Integer::intValue)).orElse(periodAmount.get(0).getPeriod());
        for (int i = 0; i < periodAmount.size(); i++) {
            if (!termList.contains(periodAmount.get(i).getPeriod().toString())) {
                continue;
            }
            GetAvailableStagesResp resp = new GetAvailableStagesResp();
            resp.setKey(periodAmount.get(i).getPeriod().toString());
            resp.setText(periodAmount.get(i).getPeriod() + "期");
            for (int j = 0; j < terms.length; j++) {
                if (periodAmount.get(i).getPeriod().intValue() == Integer.parseInt(terms[j])) {
                    resp.setMax(Optional.ofNullable(periodAmount.get(i).getMaxAmt()).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue());
                    resp.setMin(Optional.ofNullable(periodAmount.get(i).getMinAmt()).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue());
                }
            }
            if (minPeriod == periodAmount.get(i).getPeriod()) {
                resp.setIsDefault(true);
            } else {
                resp.setIsDefault(false);
            }
            list.add(resp);
        }
        return list;
    }
}
