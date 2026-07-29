package cn.caijiajia.channelcore.difference.vivo.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class VivoRepaySubmitConvert extends VivoGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoRepaySubmitRequest vivoRepaySubmitRequest = JSON.parseObject(obj.toString(), VivoRepaySubmitRequest.class);
        ValidateUtil.validate(vivoRepaySubmitRequest);
        String thirdOrderNo = vivoRepaySubmitRequest.getRepaymentDetailList().get(0).getTransRefNo();
        //查询订单信息
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        //幂等校验
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(vivoRepaySubmitRequest.getRepayRefNo(), channel);
        if (repayOrder != null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY.getCode(),
                    ChannelBusinessErrorEnum.REPEAT_REPAY.getMsg());
        }
        //获取还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(thirdOrderNo).channel(channel).build());
        List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
        String periodNos;
        Optional<OrderPlanResp> canRepayPlanOption = orderPlanList
                .stream()
                .filter(plan -> "LENDING".equals(plan.getLendStatus()))
                .findFirst();
        if (canRepayPlanOption.isPresent()) {
            //如果是正常还款或者有逾期结清模式下只取第一期
            if (!"02".equals(vivoRepaySubmitRequest.getTransCode()) || !"M0".equals(canRepayPlanOption.get().getExceedStatus())) {
                periodNos = canRepayPlanOption.get().getStageNo().toString();
                //如果传递了具体期数，就按照具体期数还款
                Integer installCnt = vivoRepaySubmitRequest.getRepaymentDetailList().get(0).getInstallCnt();
                if (installCnt != null) {
                    periodNos = installCnt + "";
                }
            } else {
                periodNos = "all";
            }
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                    ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
        }
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(vivoRepaySubmitRequest.getOpenId())
                .thirdOrderNo(thirdOrderNo)
                .repaymentId(vivoRepaySubmitRequest.getRepayRefNo())
                .repayFrom(RepayWay.MANUAL_REPAY)
                .periodNos(periodNos)
                .cardNo(vivoRepaySubmitRequest.getBankCardId())
                .extInfo(JSON.toJSONString(vivoRepaySubmitRequest))
                .build();

        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        VivoResponseBody vivoResponse = VivoResponseBody.builder().build();
        return vivoResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO还款试算异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.LEND_ORDER_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            }  else if (ChannelBusinessErrorEnum.REPEAT_REPAY.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.REPEAT_ORDER);
            }else {
                return VivoResponseBody.failure(RespVivoSysCode.OTHER_REPAY_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
