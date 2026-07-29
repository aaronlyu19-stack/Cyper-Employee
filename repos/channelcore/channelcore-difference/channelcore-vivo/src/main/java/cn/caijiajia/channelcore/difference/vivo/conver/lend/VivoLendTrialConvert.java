package cn.caijiajia.channelcore.difference.vivo.conver.lend;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendTrialRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendTrialResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendTrialResponse.VivoLendTrialRepaymentPlan;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp.PlanResp;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.*;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class VivoLendTrialConvert extends VivoGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    private static final String CONTEXT_REQ_OBJ = "context_Req_obj";

    @Override
    public Request convertorToRequest(Object obj) {
        VivoLendTrialRequest vivoLendTrialReq = JSONObject
                .parseObject(obj.toString(), VivoLendTrialRequest.class);
        ValidateUtil.validate(validator, vivoLendTrialReq);
        JSONObject json = new JSONObject();
        json.put("creditRefNo", vivoLendTrialReq.getCreditRefNo());
        json.put("repaymentMethod", vivoLendTrialReq.getRepaymentMethod());
        json.put("couponNo", vivoLendTrialReq.getCouponNo());
        HttpReqContextLocal.get().refreshArgument(CONTEXT_REQ_OBJ, vivoLendTrialReq);
        return LendTrialRequest.builder()
                .amount(vivoLendTrialReq.getTransAmt())
                .extInfo(json.toJSONString())
                .productId(null)
                .requestNo(UUID.randomUUID().toString())
                .stage(vivoLendTrialReq.getInstallTotalCnt())
                .termUnit(2).userId(vivoLendTrialReq.getOpenId())
                .couponId(vivoLendTrialReq.getCouponNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof LendTrialResponse, () -> new ServiceException("LendTrialResponse Illegal"));
        LendTrialResponse lendTrialResponse = (LendTrialResponse) obj;
        LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        VivoLendTrialRequest req = (VivoLendTrialRequest) HttpReqContextLocal.getArgs().get(CONTEXT_REQ_OBJ);
        VivoLendTrialResponse.VivoLendTrialResponseBuilder bo = VivoLendTrialResponse.builder();
        bo.transAmt(req.getTransAmt());
        bo.installTotalCnt(req.getInstallTotalCnt());
        bo.dayInterest(String.format("%.6f", trialResp.getActualAnnualFeeRate().doubleValue() / 365));
        bo.yearInterestRate(String.format("%.6f", trialResp.getActualAnnualFeeRate().doubleValue()));
        bo.allShouldRepayAmt(trialResp.getTotalRepayAmount());
        bo.interest(trialResp.getFee());
        Map<String, ArrayList<VivoLendTrialRepaymentPlan>> trialRepayPlanList = new HashMap<String, ArrayList<VivoLendTrialRepaymentPlan>>();
        ArrayList<VivoLendTrialRepaymentPlan> plans = new ArrayList<VivoLendTrialRepaymentPlan>();
        List<PlanResp> plansResp = trialResp.getPlanResps();
        for (PlanResp planResp : plansResp) {
            VivoLendTrialRepaymentPlan.VivoLendTrialRepaymentPlanBuilder
                    vltrpb = VivoLendTrialRepaymentPlan.builder();
            vltrpb.installTotalCnt(req.getInstallTotalCnt());
            vltrpb.installCnt(planResp.getPeriod());
            vltrpb.totalAmt(planResp.getAmount());
            vltrpb.payInteAmt(planResp.getFee());
            vltrpb.payPrincipalAmt(planResp.getPrincipal());
            vltrpb.payDate(cn.caijiajia.channelcore.utils.DateUtil.convert2Str(new Date(planResp.getRepaymentDate()), cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT));


            vltrpb.payPrincipalAmt(planResp.getPrincipal());
            vltrpb.payInteAmt(planResp.getFee());
            vltrpb.payOtherAmt(planResp.getWarrantyFee());

            vltrpb.payOffFlag("N");
            vltrpb.billDay(cn.caijiajia.channelcore.utils.DateUtil.convert2Str(new Date(planResp.getRepaymentDate()), cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT));
            vltrpb.payStatus("00");
            // 优惠券减免的金额
            vltrpb.reductionTotalAmt(planResp.getPreferential());

            plans.add(vltrpb.build());
        }
        trialRepayPlanList.put("PS001", plans);
        bo.trialRepayPlanList(trialRepayPlanList);
        bo.bankAreas(lendTrialResponse.getBankAreas());
        return VivoResponseBody.success(bo.build());
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException e = (ServiceException) throwable;
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.PARAM_ERROR.getCode(), e.getErrorMessage());
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), e.getErrorMessage());
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
