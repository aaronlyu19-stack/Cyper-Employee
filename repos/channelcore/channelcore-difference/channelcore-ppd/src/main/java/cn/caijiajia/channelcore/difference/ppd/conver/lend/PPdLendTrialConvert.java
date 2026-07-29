package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendTrialFeeResponse;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendTrialPlanResponse;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendTrialRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author lizhongbao
 * @description LendTrialConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class PPdLendTrialConvert extends PPdGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdLendTrialRequest ppdLendTrialRequest = JSON.parseObject(obj.toString(), PPdLendTrialRequest.class);
        ValidateUtil.validate(ppdLendTrialRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(ppdLendTrialRequest.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        String channel=HttpReqContextLocal.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        JSONObject extInfo = new JSONObject();
        extInfo.put("orderNo", ppdLendTrialRequest.getOrderNo());
        extInfo.put("loan_type", ppdLendTrialRequest.getLoanType());
        extInfo.put("term_unit", ppdLendTrialRequest.getTermUnit());
        extInfo.put("term", ppdLendTrialRequest.getTerm());
        extInfo.put("assetType", ppdLendTrialRequest.getAssetType());
        LendTrialRequest lendTrialRequest = LendTrialRequest.builder()
                .userId(userApply.getCuid())
                .requestNo(UuidUtil.uuid())
                .productId(channelParam.getString("productId"))
                .amount(ppdLendTrialRequest.getAmount())
                .stage(ppdLendTrialRequest.getPeroidNo())
                .termUnit(ppdLendTrialRequest.getTermUnit())
                .extInfo(JSON.toJSONString(extInfo))
                .build();

        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdLendTrialResponse ppdLendTrialResponse = convertLendTrialResponse((LendTrialResponse) obj);
        return ppdLendTrialResponse;
    }


    private PPdLendTrialResponse convertLendTrialResponse(LendTrialResponse response) {
        LendTrialResp lendTrialResp = (LendTrialResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        PPdLendTrialFeeResponse warryFee = new PPdLendTrialFeeResponse();
        warryFee.setChooseAble(1);
        warryFee.setServiceCode("insurance");
        warryFee.setFee(0);
        warryFee.setServiceName("综合保费");
        PPdLendTrialResponse ppdLendTrialResponse = PPdLendTrialResponse.builder()
                .repayAmount(lendTrialResp.getTotalRepayAmount())
                .principalAmount(lendTrialResp.getTotalLendAmount())
                .grossInterest(lendTrialResp.getFee())
                .receiveAmount(lendTrialResp.getTotalLendAmount())
                .assetType("irr")
                .fundCode(bankCode(lendTrialResp.getAssetBank()))
                .repayPlan(response.getRepayPlans().stream().map(plan -> {
                    //累加计算担保费
                    warryFee.setFee(warryFee.getFee() + plan.getWarrantyFee());
                    PPdLendTrialPlanResponse ppdLendTrialPlanResponse = new PPdLendTrialPlanResponse();
                    ppdLendTrialPlanResponse.setPeriodNo(plan.getPeriodNo());
                    ppdLendTrialPlanResponse.setRepayTime(plan.getDueTime() / 1000);
                    ppdLendTrialPlanResponse.setRepayAmount(plan.getAmount());
                    ppdLendTrialPlanResponse.setPrincipalAmount(plan.getPrincipal());
                    ppdLendTrialPlanResponse.setOtherFee(plan.getWarrantyFee());
                    ppdLendTrialPlanResponse.setGrossInterest(plan.getFee());
                    ppdLendTrialPlanResponse.setRemark("含本金" + plan.getPrincipal() / 100.0 + "元，利息" + plan.getFee() / 100.0 + "元，服务费" + plan.getWarrantyFee() / 100.0 + "元");
                    return ppdLendTrialPlanResponse;
                }).collect(Collectors.toList()))
                .serviceFee(Arrays.asList(warryFee))
                .build();

        return ppdLendTrialResponse;
    }

    private Integer bankCode(String bank) {
        JSONObject channelParam = configsUtil.getChannelParam(PPdSystemConstant.RouteName_Code);
        if (channelParam.containsKey("fundBankCodeMap")) {
            final JSONObject fundBankCodeMap = channelParam.getJSONObject("fundBankCodeMap");
            if (fundBankCodeMap.containsKey(bank)) {
                return fundBankCodeMap.getInteger(bank);
            }
        }
        return 99;
    }

}
