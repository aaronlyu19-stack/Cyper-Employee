package cn.caijiajia.fundcore.service.pipeline.promote;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.PromoteTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.cutline.CutLineTransService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * Created by huangshimin on 2020-05-14.
 */
@Slf4j
@Component
public class PromoteApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private CutLineTransService cutLineTransService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainDataService obtainDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        String bank = lendTransBo.getBank();
        PromoteTransBo promoteTransBo = lendTransBo.getPromoteTransBo();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        UserApplyInfoResp userInfo = null;
        JSONObject dataJson = new JSONObject();
        if (BankEnum.AIBANK.name().equals(bank)){
            userInfo = obtainDataService.getUserInfo(lendTransBo.getPromoteTransBo().getUid());
            // 提额前额度
            dataJson.put("befLimit",creditInfo.getCreditLimit());
            // 客户用信账龄
            long CreditTime = creditInfo.getCreditAt().getTime();
            dataJson.put("firstLoanTillNow",DateUtils.getMonth(new Date(new Date().getTime()-CreditTime)));
            // 身份证有效期
            dataJson.put("certValidityEndDate",userInfo.getCardValidDateEnd());
            // 客户在还呗是否有30天+逾期 （有1，无0）
            dataJson.put("partnerOverdueFlag",lendTransBo.getPromoteTransBo().getPartnerOverdueFlag());
        }

        //授信申请号
        dataJson.put(GwParamKeyConstant.CREDIT_NO,creditInfo.getCreditNo());
        // 我方授信申请
        dataJson.put(GwParamKeyConstant.CREDIT_APPLY_NO,creditInfo.getRsv1());
        // 提额申请号
        dataJson.put(GwParamKeyConstant.APPLY_NO, applyNo);
        // 申请时间
        dataJson.put(GwParamKeyConstant.APPLY_DATE, DateUtils.dateToString(lendTransBo.getLendProcess().getLendApplyTime(), DateStyle.YYYY_MM_DD.getValue()));
        // 提额信息
        dataJson.put(GwParamKeyConstant.PROMOTE_LIMIT_LOG, JSONObject.toJSON(promoteTransBo));
        // TOKEN信息
        dataJson.put(TOKEN, StringUtils.isNotBlank(lendTransBo.getAccessToken()) ? lendTransBo.getAccessToken() : "");
        // 断直连标志
        dataJson.put("cutLineMode", processContext.getFacts().getOrDefault("cutLineMode", ""));

        // 始终去查询
        CreditApplyResult creditApplyResult = new CreditApplyResult();
        if (Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_INCREASE_APPLY)).orElse(Lists.newArrayList()).contains(bank)
                && !Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_SUBMIT_INFO)).orElse(Lists.newArrayList()).contains(bank)) {
            CreditCommonResult creditCommonResult = cutLineTransService.cutLineCreditLimit(lendTransBo.getLendForm(), dataJson, BizSupportEnum.INCREASE, applyNo);
            creditApplyResult.setRetCode(creditCommonResult.getRetCode());
            creditApplyResult.setRetMsg(creditCommonResult.getRetMsg());
            creditApplyResult.setStatus(creditCommonResult.getStatus());
        } else {
            creditApplyResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.PROMOTE_APPLY, JSONObject.toJSONString(dataJson), CreditApplyResult.class);
        }
        if (BankEnum.XIANBANK.name().equals(bank)) {
            // 用于没有查询接口的场景，申请直接返回结果
            if (creditApplyResult == null) {
                creditApplyResult = new CreditApplyResult();
                creditApplyResult.setStatus(StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            } else if (!StatusEnum.PROCESS.equals(creditApplyResult.getStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, creditApplyResult.getStatus());
            }
            creditApplyResult.setUid(promoteTransBo.getUid());
            creditApplyResult.setBank(bank);
            creditApplyResult.setApplyNo(applyNo);
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
        }


        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
