package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.psbcxj;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

@Slf4j
@ESignTemplateCode(value = {"zyxj_dkqrs"})
public class PsbcDkqrsBuilder extends DefaultEsignBaseBuilder {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private Configs configs;

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo) {
        Map<String, Object> paramsMap = super.build(lendTransBo);
        paramsMap.put(SIGN_DAY, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD));
        paramsMap.put(PRINCIPLE, MoneyUtil.fen2YuanString(lendTransBo.getLendForm().getAmount()));
        paramsMap.put(STAGE, lendTransBo.getLendForm().getTotalStage().toString());
        paramsMap.put(LEND_CARD_NO, lendTransBo.getLendForm().getCreditCardNo());
        String bankPlanRepayDate = String.valueOf(getBankPlanRepayDate(lendTransBo.getLendForm().getUid()));
        paramsMap.put(BANK_PLAN_REPAY_DATE,  bankPlanRepayDate);
        paramsMap.put("bankPlanRepayDate1", bankPlanRepayDate);
        CreditInfoWithBLOBs creditInfo = JSONObject.parseObject(JSONObject.toJSONString(lendTransBo.getDataJson().get("creditInfo")), CreditInfoWithBLOBs.class);
        paramsMap.put("outerOrderNo", creditInfo.getRsv1());
        paramsMap.put("outerRequestNo", lendTransBo.getLendProcess().getApplyNo());
        JSONObject jsonObject = JSONObject.parseObject(creditInfo.getResponseInfo());
        JSONObject respJson = JSONObject.parseObject(jsonObject.get("respJson").toString());
        JSONObject rateList = JSONObject.parseObject(respJson.get("rateList").toString());
        paramsMap.put("rateType", new BigDecimal(String.valueOf(rateList.get(String.valueOf(lendTransBo.getLendForm().getTotalStage())))).multiply(HUNDRED).setScale(2, BigDecimal.ROUND_HALF_UP));
        LendForm lendForm = lendTransBo.getLendForm();
        paramsMap.put("loanUsage", getLoanUse(lendForm.getComUseType(), lendForm.getBank()));
        return paramsMap;
    }

    private Object getLoanUse(String comUseType, String bank) {
        List<GetLoanUseResp> getLoanUseResps = configs.getLoanUseConfig().get(bank);
        GetLoanUseResp useResp = getLoanUseResps.stream().filter(loanUse -> loanUse.getKey().equals(comUseType)).findFirst().orElse(GetLoanUseResp.builder()
                .label("日常消费")
                .build());
        return useResp.getLabel();
    }

    private Integer getBankPlanRepayDate(String uid) {
        List<StageOrder> inLendingOrderByUid = stageOrderService.getInLendingOrderByUid(uid);
        if (CollectionUtils.isNotEmpty(inLendingOrderByUid)) {
            StageOrder stageOrder = inLendingOrderByUid.get(0);
            StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), 1);
            return Optional.of(stagePlan).map(StagePlan::getRepayDate).map(date -> new DateTime(date).dayOfMonth().get()).orElseGet(() -> getBankPlanRepayDate());
        }
        return getBankPlanRepayDate();
    }

    private Integer getBankPlanRepayDate() {
        int day = DateTime.now().dayOfMonth().get();
        return day > 28 ? 28 : day;
    }

    @Override
    public Map<String, String> build(ContractReq contractReq) {
        Map<String, String> params = Maps.newHashMap();
        if (contractReq.getParams() != null && !contractReq.getParams().isEmpty()) {
            params.putAll(contractReq.getParams());
        }
        String uid = StringUtils.isNotBlank(contractReq.getKey()) ? contractReq.getKey() : ParameterThreadLocal.getUid();
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(uid).bank(contractReq.getBankEnum())
                .assetId(contractReq.getBankEnum()).build());
        JSONObject rateJson = Optional.ofNullable(creditInfo).map(CreditInfoWithBLOBs::getResponseInfo)
                .map(respInfo -> JSONObject.parseObject(respInfo)).map(jsonObject -> jsonObject.get("respJson"))
                .map(respJson -> JSONObject.parseObject(respJson.toString())).map(jsonObject -> jsonObject.get("rateList"))
                .map(rateList -> JSONObject.parseObject(rateList.toString())).orElse(null);
        Optional.ofNullable(rateJson).ifPresent(rate -> {
            if (params.containsKey("stage") && rate.get(params.get("stage")) != null) {
                params.put("rateType", new BigDecimal(String.valueOf(rate.get(params.get("stage")))).multiply(HUNDRED).setScale(2, BigDecimal.ROUND_HALF_UP).toString());
            }
        });
        Optional.ofNullable(creditInfo).map(CreditInfoWithBLOBs::getRsv1).ifPresent(requestNo -> {
            params.put("outerOrderNo", requestNo);
            params.put("outerRequestNo", requestNo);
        });
        String bankPlanRepayDate = String.valueOf(getBankPlanRepayDate(uid));
        params.put(BANK_PLAN_REPAY_DATE, bankPlanRepayDate);
        params.put("bankPlanRepayDate1", bankPlanRepayDate);
        log.info("contractReq返回的参数：{}", JSONObject.toJSONString(params));
        return params;
    }
}
