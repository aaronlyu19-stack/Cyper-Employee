package cn.caijiajia.channelcore.difference.vivo.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayQueryRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayQueryResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class VivoRepayQueryConvert extends VivoGroovyHttpConvertor {

    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoRepayQueryRequest vivoRepayQueryRequest = JSON.parseObject(obj.toString(), VivoRepayQueryRequest.class);
        ValidateUtil.validate(vivoRepayQueryRequest);

        RepayQueryRequest repayQueryRequest = convertRepayQueryRequest(vivoRepayQueryRequest);
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        VivoResponseBody vivoResponse = VivoResponseBody.builder().build();
        VivoRepayQueryResponse vivoRepayQueryResponse = convertRepayQueryResponse((RepayQueryResponse) obj);
        vivoResponse.setData(vivoRepayQueryResponse);
        return vivoResponse;
    }

    private RepayQueryRequest convertRepayQueryRequest(VivoRepayQueryRequest request) {
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder()
                .userId(request.getOpenId())
                .repaymentId(request.getRepayRefNo())
                .build();

        return repayQueryRequest;
    }

    public VivoRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse response) {
        VivoRepayQueryResponse vivoResponse = new VivoRepayQueryResponse();
        vivoResponse.setPartnerBusinessTime(DateUtil.convert2Str(new Date(response.getResultTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        VivoRepayQueryResponse.RepaymentResult repaymentResult = new VivoRepayQueryResponse.RepaymentResult();
        vivoResponse.setRepaymentResult(repaymentResult);
        repaymentResult.setPartnerRepayRefNo(response.getInnerSerial());
        repaymentResult.setRepayRefNo(response.getRepaymentId());
        repaymentResult.setPartnerBusinessTime(DateUtil.convert2Str(new Date(response.getCreateTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        repaymentResult.setRepaymentType("00");
        repaymentResult.setTransStatus(convertTransStatus(response.getResult()));
        repaymentResult.setResultDetail("99");
        repaymentResult.setFailReason(StringUtils.substring(response.getRemark(),0,128));
        //获取默认卡片
        UserInfo userInfo = userService.queryByCuidAndChannel(response.getUserId(), HttpReqContextLocal.getChannel());
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(response.getUserId(), HttpReqContextLocal.getChannel(), userInfo.getDefaultRepayCard());
        repaymentResult.setBankCardId(bindCard.getBankCardNo());
        List<VivoRepayQueryResponse.RepaymentResultDetail> repaymentLogResult = new ArrayList<>();
        repaymentResult.setRepaymentLogResult(repaymentLogResult);
        if (response.getResult().equals(RespChannelCoreCode.STATUS_S.getCode())) {
            repaymentResult.setActualPayTotalAmt(response.getAmount());
            repaymentResult.setActualPayPrincipalAmt(response.getPrincipal());
            repaymentResult.setActualPayInteAmt(response.getFee());
            repaymentResult.setActualPayFineAmt(response.getInterest() + response.getLateFee());
            repaymentResult.setActualPayPrepay(response.getPrepaymentFee());
            repaymentResult.setActualPayOtherAmt(response.getWarrantyFee());
            RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.get().getArguments().get("serviceDataRepayOrder");
            VivoRepaySubmitRequest vivoRepaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), VivoRepaySubmitRequest.class);
            OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan");
            List<OrderPlanResp> planRespList = (List<OrderPlanResp>) HttpReqContextLocal.get().getArguments().get("serviceDataPlan");
            //查询和回调还款结果中的明细repaymentLogResult如果是结清需要合并
            //提取非提前结清订单列表
            List<OrderPlanResp> notPreyPayList = planRespList
                    .stream()
                    .filter(plan -> !(plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate())))
                    .collect(Collectors.toList());
            for (OrderPlanResp orderPlanResp : notPreyPayList) {
                VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
                repaymentResultDetail.setTransRefNo(response.getThirdOrderNo());
                repaymentResultDetail.setInstallCnt(orderPlanResp.getStageNo());
                OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
                repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
                repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                repaymentResultDetail.setTransCode(vivoRepaySubmitRequest!=null?vivoRepaySubmitRequest.getTransCode():"00");
                repaymentResultDetail.setActualPayAmt(orderPlanResp.getAmount() - orderPlanResp.getLeftAmount());
                repaymentResultDetail.setActualPayPrincipalAmt(orderPlanResp.getPrincipal() - orderPlanResp.getLeftPrincipal());
                repaymentResultDetail.setActualPayInteAmt(orderPlanResp.getFee() - orderPlanResp.getLeftFee());
                repaymentResultDetail.setActualPayFineAmt(orderPlanResp.getLateFee() + orderPlanResp.getInterest() - orderPlanResp.getLeftLateFee() - orderPlanResp.getLeftInterest());
                repaymentResultDetail.setActualPayPrepayFee(orderPlanResp.getPrepaymentFee() - orderPlanResp.getLeftPrepaymentFee());
                repaymentResultDetail.setActualPayOtherAmt(orderPlanResp.getWarrantyFee() - orderPlanResp.getLeftWarrantyFee());
                repaymentLogResult.add(repaymentResultDetail);
            }

            //提取提前结清订单列表
            List<OrderPlanResp> preyPayList =planRespList
                    .stream()
                    .filter(plan -> plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(preyPayList)) {
                VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
                for (OrderPlanResp orderPlanResp : preyPayList) {

                    repaymentResultDetail.setTransRefNo(response.getThirdOrderNo());
                    repaymentResultDetail.setInstallCnt(preyPayList.get(0).getStageNo());
                    OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
                    repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
                    repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                    repaymentResultDetail.setTransCode(vivoRepaySubmitRequest!=null?vivoRepaySubmitRequest.getTransCode():"00");
                    repaymentResultDetail.setActualPayAmt(repaymentResultDetail.getActualPayAmt()+orderPlanResp.getAmount() - orderPlanResp.getLeftAmount());
                    repaymentResultDetail.setActualPayPrincipalAmt(repaymentResultDetail.getActualPayPrincipalAmt()+orderPlanResp.getPrincipal() - orderPlanResp.getLeftPrincipal());
                    repaymentResultDetail.setActualPayInteAmt(repaymentResultDetail.getActualPayInteAmt()+orderPlanResp.getFee() - orderPlanResp.getLeftFee());
                    repaymentResultDetail.setActualPayFineAmt(repaymentResultDetail.getActualPayFineAmt()+orderPlanResp.getLateFee() + orderPlanResp.getInterest() - orderPlanResp.getLeftLateFee() - orderPlanResp.getLeftInterest());
                    repaymentResultDetail.setActualPayPrepayFee(repaymentResultDetail.getActualPayPrepayFee()+orderPlanResp.getPrepaymentFee() - orderPlanResp.getLeftPrepaymentFee());
                    repaymentResultDetail.setActualPayOtherAmt(repaymentResultDetail.getActualPayOtherAmt()+orderPlanResp.getWarrantyFee() - orderPlanResp.getLeftWarrantyFee());
                }
                    repaymentLogResult.add(repaymentResultDetail);



            }
        }

        return vivoResponse;
    }

    private String convertTransStatus(String result) {
        switch (result) {
            case "S":
                return "00";
            case "P":
                return "01";
            case "U":
            case "F":
                return "02";
            default:
                return "02";
        }
    }

    private String convertOrderStatus(String lendStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                return "03";
            case "PAY_OFF":
                return "05";
            case "EXCEED":
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "04";
            default:
                return null;
        }
    }

    private String convertPlanStatus(String lendStatus, String exceedStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                if ("M0".equals(exceedStatus)) {
                    return "00";
                } else {
                    return "05";
                }
            case "PAY_OFF":
                return "03";
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "05";
            default:
                return null;
        }
    }
    
    @Override
    public Response exceptionConvert(Throwable throwable) {
    	if (throwable instanceof ServiceException) {
			ServiceException e = (ServiceException)throwable;
			if (e.getErrorCode().equals(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode()))
				return VivoResponseBody.failure(RespVivoSysCode.S00013);
			if (e.getErrorCode().equals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode()))
				return VivoResponseBody.failure(RespVivoSysCode.S00012);
			if (e.getErrorCode().equals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode()))
				return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), e.getErrorMessage());
		}
    	return super.exceptionConvert(throwable);
    }
}
