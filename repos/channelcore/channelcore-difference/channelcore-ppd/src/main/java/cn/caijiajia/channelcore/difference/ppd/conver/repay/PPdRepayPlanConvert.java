package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayPlanRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayPlanResponse;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class PPdRepayPlanConvert extends PPdGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private RepayBasicServiceImpl repayBasicServiceImpl;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdRepayPlanRequest ppdRepayPlanRequest = JSON.parseObject(obj.toString(), PPdRepayPlanRequest.class);
        ValidateUtil.validate(ppdRepayPlanRequest);

        RepayPlanRequest repayPlanRequest = convertRepayPlanRequest(ppdRepayPlanRequest);
        return repayPlanRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdRepayPlanResponse ppdRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        return ppdRepayPlanResponse;
    }

    private RepayPlanRequest convertRepayPlanRequest(PPdRepayPlanRequest request) {
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        RepayPlanRequest repayPlanRequest = RepayPlanRequest.builder()
                .userId(userApply.getCuid())
                .thirdOrderNo(request.getLoanNo())
                .build();

        return repayPlanRequest;
    }

    private PPdRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            String channel = HttpReqContextLocal.getChannel();
            UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(response.getUserId(), HttpReqContextLocal.getChannel());
            LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");
            OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceData");
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(response.getUserId(), channel, lendOrder.getBankCardNo());
            List<RepayOrder> repayOrderList = repayBasicServiceImpl.fundOrderByChannelAndOrderNoAndRepaySuc(HttpReqContextLocal.getChannel()
                    , lendOrder.getOrderNo());
            PPdRepayPlanResponse ppdRepayPlanResponse = PPdRepayPlanResponse.builder()
                    .orderNo(userApply.getSerial())
                    .openBank(bindCard.getBankCode())
                    .bankCard(bindCard.getBankCardNo())
                    .canRepay("M0".equals(orderInfoResp.getExceedStatus())?1:0)
                    //阳关消金T+2,其他资方T+1
                    .canPrepayTime("YGXJCFC".equals(orderInfoResp.getBank())?DateUtils.addDays(lendOrder.getLendDate(), 2).getTime() / 1000:DateUtils.addDays(lendOrder.getLendDate(), 1).getTime() / 1000)
                    .repaymentPlan(convertPlan(repayOrderList,orderInfoResp))
                    .orderRate(orderInfoResp.getAnnualFeeRate().divide(BigDecimal.valueOf(100),2, RoundingMode.HALF_UP).floatValue())
                    .build();
            return ppdRepayPlanResponse;
        }
        return null;
    }

    private List<PPdRepayPlanResponse.RepaymentPlan> convertPlan(List<RepayOrder> repayOrderList , OrderInfoResp orderInfoResp) {
        List<PPdRepayPlanResponse.RepaymentPlan> list = new ArrayList<>();
        List<OrderPlanResp> planInfoList = orderInfoResp.getPlans();
        if(CollectionUtils.isNotEmpty(planInfoList)){
            planInfoList.stream().forEach(planInfo -> {
                PPdRepayPlanResponse.RepaymentPlan repayPlan = PPdRepayPlanResponse.RepaymentPlan.builder()
                        .periodNo(String.valueOf(planInfo.getStageNo()))
                        .dueTime(planInfo.getRepaymentDate().getTime() / 1000)
                        .amount(planInfo.getAmount())
                        .principalAmount(planInfo.getPrincipal())
                        .interestFee(planInfo.getFee())
                        .overdueFee(planInfo.getLateFee() + planInfo.getInterest())
                        .otherFee(planInfo.getPrepaymentFee() + planInfo.getWarrantyFee())
                        .paidAmount(planInfo.getAmount() - planInfo.getLeftAmount())
                        .paidPrincipalAmount(planInfo.getPrincipal() - planInfo.getLeftPrincipal())
                        .paidInterestFee(planInfo.getFee() - planInfo.getLeftFee())
                        .paidOverdueFee(planInfo.getLateFee() + planInfo.getInterest() - planInfo.getLeftLateFee() - planInfo.getLeftInterest())
                        .paidOtherFee(planInfo.getPrepaymentFee() + planInfo.getWarrantyFee() - planInfo.getLeftPrepaymentFee() - planInfo.getLeftWarrantyFee())
                        .waiverFee(0)
                        .payType(5)
                        .billStatus(convertPlanStatus(planInfo.getLendStatus(), planInfo.getExceedStatus()))
                        .settleType(judgeSettleType(repayOrderList,planInfo))
                        .successTime(planInfo.getRepaidAt() != null ? planInfo.getRepaidAt().getTime() / 1000 : null)
                        .canRepayTime(planInfo.getRepaymentDate().getTime() / 1000)
                        .remark("含本金" + planInfo.getPrincipal() / 100.0 + "元，利息&手续费" + (planInfo.getFee() + planInfo.getWarrantyFee() + planInfo.getPrepaymentFee()) / 100.0 + "元，逾期费" + (planInfo.getLateFee() + planInfo.getInterest()) / 100.0 + "元")
                        .isAbleDefer(0)
                        .build();
                list.add(repayPlan);
            });
        }

        return list;
    }


    private int convertPlanStatus(String lendStatus, String exceedStatus) {
        Integer code = PlanStatusEnum.from(lendStatus, exceedStatus);
//        if (code == 1) {
//            return 1;
//        } else if (code == 2) {
//            return 3;
//        } else if (code == 3) {
//            return 4;
//        } else {
//            return 1;
//        }
        return code;
    }

    private int judgeSettleType(List<RepayOrder> repayOrderList,OrderPlanResp planInfo) {
        int result = 3;
        List<Integer> repayOrderPayoff = new ArrayList<Integer>() ,
                repayOrderSingle = new ArrayList<Integer>()  ;
        if(CollectionUtils.isNotEmpty(repayOrderList)){
            for (RepayOrder repayOrder:repayOrderList) {
                if ("PAYOFF".equals(repayOrder.getRepayType())) {
                    repayOrderPayoff.addAll(JSONArray.parseArray(repayOrder.getStages(),Integer.class))  ;
                } else if ("SINGLE".equals(repayOrder.getRepayType())) {
                    repayOrderSingle.addAll(JSONArray.parseArray(repayOrder.getStages(),Integer.class))  ;
                }
            }
        }

        if (repayOrderPayoff.contains(planInfo.getStageNo())) result = 1; //结清还款
        if (repayOrderSingle.contains(planInfo.getStageNo())) result = 3; //单期还款
        return result ;
    }
    
    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        PPdOutDTO out = PPdOutDTO.builder().build();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            //针对退汇订单特殊处理
            if (ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(se.getErrorCode())) {
                try {
                    String channel = HttpReqContextLocal.getChannel();
                    LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");
                    UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(lendOrder.getCuid(), HttpReqContextLocal.getChannel());
                    OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
                    BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), channel, lendOrder.getBankCardNo());
                    List<RepayOrder> repayOrderList = repayBasicServiceImpl.fundOrderByChannelAndOrderNoAndRepaySuc(HttpReqContextLocal.getChannel()
                            , lendOrder.getOrderNo());
                    PPdRepayPlanResponse ppdRepayPlanResponse = PPdRepayPlanResponse.builder()
                            .orderNo(userApply.getSerial())
                            .openBank(bindCard.getBankCode())
                            .bankCard(bindCard.getBankCardNo())
                            .canRepay("M0".equals(orderInfoResp.getExceedStatus())?1:0)
                            //阳关消金T+2,其他资方T+1
                            .canPrepayTime("YGXJCFC".equals(orderInfoResp.getBank()) ? DateUtils.addDays(lendOrder.getLendDate(), 2).getTime() / 1000 : DateUtils.addDays(lendOrder.getLendDate(), 1).getTime() / 1000)
                            .repaymentPlan(convertPlan(repayOrderList, orderInfoResp))
                            .build();
                    return PPdOutDTO.success(ppdRepayPlanResponse);
                }catch (Exception e){
                    logger.error("拍拍贷退汇还款计划异常：",e);
                    throw  e;
                }
            }else{
                out.setCode(RespPPdSysCode.ERROR_500.getCode());
                out.setMsg(errMsg);
            }
        }
        out.setCode(RespPPdSysCode.ERROR_500.getCode());
        out.setMsg(errMsg);
        return out;
    }
}
