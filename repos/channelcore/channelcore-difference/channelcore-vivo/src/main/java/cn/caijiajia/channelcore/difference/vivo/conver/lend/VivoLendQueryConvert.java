package cn.caijiajia.channelcore.difference.vivo.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendQueryRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendQueryResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendQueryResponse.VivoLendQueryRepaymentPlan;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.difference.vivo.service.BlockService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.OrdersInfo.PlanInfo;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class VivoLendQueryConvert extends VivoGroovyHttpConvertor {
    @Autowired
    private Validator validator;

    @Autowired
    private BlockService blockService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoLendQueryRequest vivoLendQuery = JSONObject
                .parseObject(obj.toString(), VivoLendQueryRequest.class);
        ValidateUtil.validate(validator, vivoLendQuery);
        return LendQueryRequest.builder()
                .userId(vivoLendQuery.getOpenId())
                .thirdOrderNo(vivoLendQuery.getTransRefNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendQueryResponse resp = (LendQueryResponse) obj;
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");
        VivoLendQueryResponse.VivoLendQueryResponseBuilder vivoResp = VivoLendQueryResponse.builder();
        String result = resp.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) vivoResp.status("00");
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) vivoResp.status("02");
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) vivoResp.status("01");
        vivoResp.partnerTransRefNo(lendOrder.getOrderNo());
        if (StringUtils.isBlank(lendOrder.getOrderNo())) {
            vivoResp.waitingDays(0);
        } else
            vivoResp.waitingDays(1);//等待重新申请天数
        VivoLendQueryResponse.LendQueryDebtDetail.LendQueryDebtDetailBuilder debtd = VivoLendQueryResponse.
                LendQueryDebtDetail.builder();
        debtd.transRefNo(resp.getThirdOrderNo());
        debtd.partnerTransRefNo(lendOrder.getOrderNo());
        debtd.transAmt(lendOrder.getAmount().intValue());
        debtd.installTotalCnt(lendOrder.getStage());
        debtd.installCnt(1);
        debtd.transTime(DateUtil.format(lendOrder.getCreatedAt(), "yyyyMMdd HHmmss"));
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            OrdersInfo orders = (OrdersInfo) HttpReqContextLocal.getArgs().get("serviceData");
            debtd.loanTime(DateUtil.format(orders.getCreatedAt(), "yyyyMMdd HHmmss"));
            debtd.yearInterest(String.format("%.6f", orders.getOriginAnnualFeeRate().doubleValue() / 100));
            debtd.dayInterest(String.format("%.6f", orders.getFeeRate().doubleValue() / 30));
            debtd.yearTotalFeeRate(String.format("%.6f", orders.getOriginAnnualFeeRate().doubleValue() / 100));
            debtd.dayTotalFeeRate(String.format("%.6f", orders.getFeeRate().doubleValue() / 30));
            if (orders.getLendStatus().equals(LendOrderStatusEnum.PAY_OFF.name())) {
                debtd.status("05"); //已还清
            } else if (orders.getExceedDay() > 1) {
                debtd.status("04"); //逾期
            } else {
                debtd.status("03"); //已放款未结清
            }
            vivoResp.waitingDays(0);
            debtd.loanTime(DateUtil.format(orders.getCreatedAt(), "yyyyMMdd HHmmss"));
            List<PlanInfo> orderPlan = orders.getPlanInfoList();
            List<VivoLendQueryResponse.VivoLendQueryRepaymentPlan> planList = new ArrayList<VivoLendQueryResponse.VivoLendQueryRepaymentPlan>();
            for (PlanInfo planInfo : orderPlan) {
                VivoLendQueryRepaymentPlan.VivoLendQueryRepaymentPlanBuilder lqrpb = VivoLendQueryRepaymentPlan.builder();
                lqrpb.transRefNo(lendOrder.getSerial());
                lqrpb.installTotalCnt(lendOrder.getStage());
                lqrpb.installCnt(planInfo.getStageNo());
                lqrpb.totalAmt(planInfo.getAmount());
                lqrpb.actualTotalAmt(planInfo.getPaidAmount());//实还总金额
                lqrpb.payPrincipalAmt(planInfo.getPrincipal());
                lqrpb.actualPayPrincipalAmt(planInfo.getPaidPrincipal());//实还本金金额
                lqrpb.payInteAmt(planInfo.getFee());//应还利息金额
                lqrpb.actualPayInteAmt(planInfo.getPaidFee());//实还利息金额
                lqrpb.payFineInteAmt(planInfo.getInterest());//应还罚息金额
                lqrpb.actualPayFineInteAmt(planInfo.getPaidInterest());//实还罚息金额
                lqrpb.payFee(planInfo.getPrepaymentFee());//应还手续费
                lqrpb.actualPayFee(planInfo.getPaidPrepaymentFee());//实还手续费
                lqrpb.payOtherAmt(planInfo.getWarrantyFee());//应还其他费用
                lqrpb.actualPayOtherAmt(planInfo.getPaidWarrantyFee());//实还其他费用
                lqrpb.payOffFlag("N");
                lqrpb.payStatus("00");
                if (planInfo.getLendStatus().equals(LendOrderStatusEnum.PAY_OFF.name())) {
                    lqrpb.payOffFlag("Y");
                    lqrpb.payStatus("03");
                    lqrpb.actualPayTime(cn.caijiajia.channelcore.utils.DateUtil.convert2Str(planInfo.getRepaidAt(), cn.caijiajia.channelcore.utils.DateUtil.SIMPLE_DATE_TIME_FORMAT));
                }
                lqrpb.payDate(cn.caijiajia.channelcore.utils.DateUtil.convert2Str(planInfo.getRepaymentDate(), cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT));
                lqrpb.reductionTotalAmt(planInfo.getCouponFeeDownAmount() + planInfo.getCouponWarrantyFeeDownAmount());
                lqrpb.reductionInteAmt(planInfo.getCouponFeeDownAmount());
                lqrpb.reductionOtherAmt(planInfo.getCouponWarrantyFeeDownAmount());
                planList.add(lqrpb.build());
            }
            debtd.repaymentPlanList(planList);
        }
        vivoResp.debtRecord(debtd.build());

        Integer blockDays = blockService.blockDays(lendOrder.getUid());
        if (blockDays > 0) {
			vivoResp.waitingDays(blockDays);
        }

        VivoResponseBody response = VivoResponseBody.builder().build();
        response.setData(vivoResp.build());
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException e = (ServiceException) throwable;
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.S00012);
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), e.getErrorMessage());
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            logger.warn("系统异常", throwable);
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), RespVivoSysCode.BIZ_ERROR.getMsg());
        }
    }
}
