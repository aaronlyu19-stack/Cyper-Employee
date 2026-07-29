package cn.caijiajia.channelcore.difference.zhongan.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendTrialRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp.PlanResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.*;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_NOT_EXIST;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class ZhonganLendTrialConvert extends ZhonganGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    private Map<String, Object> assetBankMap = ImmutableMap.of("BQDBANK", "青岛银行", "JDJR", "盛京银行", "HTBANK", "华通银行");

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganLendTrialRequest zhonganLendTrialReq = JSON
                .parseObject(obj.toString(), ZhonganLendTrialRequest.class);
        ValidateUtil.validate(validator, zhonganLendTrialReq);
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(zhonganLendTrialReq.getThirdUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        return LendTrialRequest.builder()
                .amount(zhonganLendTrialReq.getLoanAmount())
                .requestNo(UUID.randomUUID().toString())
                .stage(zhonganLendTrialReq.getTotalInstallmentNo())
                .termUnit(2).userId(userApply.getCuid())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        List<PlanResp> plans = trialResp.getPlanResps();
        List<ZhonganLendTrialResponse.Installment> installmentList = new ArrayList<>();
        Integer totalPrincipal = 0;
        Integer totalInterest = 0;
        Integer totalWarrantyFee = 0;
        for (PlanResp planResp : plans) {
            Integer principal = planResp.getPrincipal();
            Integer interest = planResp.getFee();
            Integer warrantyFee = planResp.getWarrantyFee();
            totalPrincipal = totalPrincipal + principal;
            totalInterest = totalInterest + interest;
            totalWarrantyFee = totalWarrantyFee + warrantyFee;
            installmentList.add(ZhonganLendTrialResponse.Installment.builder()
                    .principal(principal)
                    .interest(interest)
                    .charge(warrantyFee)
                    .amount(planResp.getAmount())
                    .agreedRepayDate(DateUtil.format(new Date(planResp.getRepaymentDate()), "yyyy-MM-dd"))
                    .latestRepayDate(DateUtil.format(new Date(planResp.getRepaymentDate()), "yyyy-MM-dd"))
                    .installmentNo(planResp.getPeriod())
                    .freePrincipal(0).freeInterest(0).freeCharge(0)
                    .build());
        }
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        JSONObject assetBankMapJson = channelParam.getJSONObject("assetBankMap");
        if (assetBankMapJson != null && !assetBankMapJson.isEmpty()) {
            assetBankMap.putAll(assetBankMapJson.getInnerMap());
        }
        ZhonganLendTrialResponse.ZhonganLendTrialResponseBuilder trialBuilder =
                ZhonganLendTrialResponse.builder();
        trialBuilder.trialDate(System.currentTimeMillis())
                .interestRate(String.format("%.4f", trialResp.getRealAnnualFeeRate().doubleValue()))
                .interestType("1").totalAmount(trialResp.getTotalRepayAmount()).totalPrincipal(totalPrincipal)
                .totalInterest(totalInterest).totalCharge(totalWarrantyFee)
                .installmentList(installmentList);
        if (StringUtils.isNotBlank(trialResp.getAssetBank())) {
            trialBuilder.fundName(assetBankMap.get(trialResp.getAssetBank()) != null ?
                    (String) assetBankMap.get(trialResp.getAssetBank()) : "");
            trialBuilder.fundCode(trialResp.getAssetBank());
        }
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(trialBuilder.build());
        return zhonganResponseBody;
    }

}
