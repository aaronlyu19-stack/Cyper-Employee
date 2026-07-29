package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderLabelWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderLabel;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.SettleAdvanceHandlerService;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayPlanRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayPlanResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongStagePlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendLabelEnum;
import cn.caijiajia.channelcore.enums.LendLabelStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class JingdongRepayPlanConvert extends JingdongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private JingdongStagePlanService jingdongStagePlanService;
    @Autowired
    private IRepayPlanService repayPlanService;
    @Autowired
    private LendOrderLabelWrapMapper lendOrderLabelWrapMapper;
    @Autowired
    private SettleAdvanceHandlerService settleAdvanceHandlerService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepayPlanRequest jingdongRepayPlanRequest = JSON.parseObject(obj.toString(), JingdongRepayPlanRequest.class);
        ValidateUtil.validate(jingdongRepayPlanRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(jingdongRepayPlanRequest.getPaymentNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        return RepayPlanRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .build();

    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayPlanResponse((RepayPlanResponse) obj);
    }

    private JingdongRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse repayPlanResponse) {
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        List<JingdongRepayPlanResponse.RepaymentPlan> repayPlanInfo = new ArrayList<>();
        Integer repaymentTotalAmount = 0;
        Integer principal = 0;
        Integer interest = 0;
        Integer punish = 0;
        Integer guaranteeAmt = 0;
        Integer repaymentRealTotalAmount = 0;

        List<OrderPlanResp> repayPlans = orderInfoResp.getPlans();
        if (CollectionUtils.isNotEmpty(repayPlans)) {
            Map stageRepaymentDate = new HashMap();
            for (OrderPlanResp planResponse : repayPlans) {
                if(Indicator.Y.name().equals(planResponse.getSoldPayoff())){
                    repayPlanService.dealSoldPayOffPlanResp(planResponse);
                }
                Integer overdueDays = DateUtil.getDiffDays(planResponse.getRepaymentDate(), DateUtil.getNewDate());
                JingdongRepayPlanResponse.RepaymentPlan repaymentPlan = JingdongRepayPlanResponse.RepaymentPlan.builder().build();
                repaymentPlan.setPaymentPeriod(String.valueOf(planResponse.getStageNo()));
                stageRepaymentDate.put(planResponse.getStageNo(), planResponse.getRepaymentDate());
                //当期计息开始时间: 第一期为订单借款日期；第二期为第一期应还款日+1，依此类推
                if (1 == planResponse.getStageNo()) {
                    repaymentPlan.setInterestStartTime(DateUtil.convert2Str(orderInfoResp.getLendTime(), DATE_TIME_FORMAT));
                } else {
                    repaymentPlan.setInterestStartTime(DateUtil.convert2Str(
                            DateUtil.getDateAddN((Date) stageRepaymentDate.get(planResponse.getStageNo() - 1), 1), DATE_TIME_FORMAT));
                }
                //当期计息结束时间
                repaymentPlan.setInterestEndTime(DateUtil.convert2Str(planResponse.getRepaymentDate(), DATE_TIME_FORMAT));
                repaymentPlan.setRepaymentDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DATE_TIME_FORMAT));
                //是否逾期
                boolean hasExceed = !"PAY_OFF".equals(planResponse.getLendStatus()) &&
                        !"M0".equalsIgnoreCase(planResponse.getExceedStatus())&&
                        !Indicator.Y.name().equals(planResponse.getSoldPayoff());
                //应还
                repaymentPlan.setTotalAmount(planResponse.getAmount());
                repaymentPlan.setPrincipalAmount(planResponse.getPrincipal());
                repaymentPlan.setInterestAmount(planResponse.getFee());
                repaymentPlan.setPoundageAmount(0);
                repaymentPlan.setPunishAmount(planResponse.getInterest());
                repaymentPlan.setLiquidatedDamages(planResponse.getPrepaymentFee());
                repaymentPlan.setRepeatInterest(0);
                repaymentPlan.setInsuranceAmt(0);
                repaymentPlan.setGuaranteeAmt(planResponse.getWarrantyFee());
                repaymentPlan.setPaymentStatus(hasExceed ? "OVERDUE" : jingdongStagePlanService.convertPlanStatus(planResponse));
                //实还
                repaymentPlan.setRepaymentRealTime(jingdongStagePlanService.repaymentRealTime(planResponse));
                repaymentPlan.setRepaymentRealAmount(planResponse.getAmount() - planResponse.getLeftAmount());
                repaymentPlan.setPrincipalRealAmount(planResponse.getPrincipal() - planResponse.getLeftPrincipal());
                repaymentPlan.setPoundageRealAmount(0);
                repaymentPlan.setInterestRealAmount(planResponse.getFee() - planResponse.getLeftFee());
                repaymentPlan.setRealLiquidatedDamages(planResponse.getPrepaymentFee() - planResponse.getLeftPrepaymentFee());
                repaymentPlan.setPunishRealAmount(planResponse.getInterest() - planResponse.getLeftInterest());
                repaymentPlan.setRealRepeatInterest(0);
                repaymentPlan.setRealInsuranceAmt(0);
                repaymentPlan.setRealGuaranteeAmt(planResponse.getWarrantyFee() - planResponse.getLeftWarrantyFee());
                repaymentPlan.setOverdueDays(hasExceed ? overdueDays : 0);

                String repaymentAvailable;
                if ("LENDING".equals(planResponse.getLendStatus()) && overdueDays >= 0 && !Indicator.Y.name().equals(planResponse.getSoldPayoff())) {
                    repaymentAvailable = "1";
                } else {
                    repaymentAvailable = "0";
                }
                repaymentPlan.setRepaymentAvailable(repaymentAvailable);
                repaymentPlan.setOverdueReduceAmount(0);
                repayPlanInfo.add(repaymentPlan);

                repaymentTotalAmount += planResponse.getAmount();
                principal += planResponse.getPrincipal();
                interest += planResponse.getFee();
                punish += planResponse.getInterest();
                guaranteeAmt += planResponse.getWarrantyFee();
                repaymentRealTotalAmount += (planResponse.getAmount() - planResponse.getLeftAmount());

            }
        }

        JingdongRepayPlanResponse data = JingdongRepayPlanResponse.builder().build();
        data.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        data.setPaymentNo(repayPlanResponse.getThirdOrderNo());
        data.setRepaymentTotalAmount(repaymentTotalAmount);
        data.setPrincipal(principal);
        data.setInterest(interest);
        data.setPoundageAmount(0);
        data.setPunish(punish);
        data.setInsuranceAmt(0);
        data.setGuaranteeAmt(guaranteeAmt);
        data.setRepaymentRealTotalAmount(repaymentRealTotalAmount);
        // 0否  1是 由资方决定本次 还款是否可结清 还款，默认不可以。我们conplus配置的 = 1表示不支持提前结清，这里需要转换状态值
        boolean settleAdvanceByLabel = configsUtil.commonInGray(CommonGraySwitch.SETTLE_ADVANCE_BY_LABEL, JingdongSystemConstant.RouteName_Code, repayPlanResponse.getUserId());
        if(settleAdvanceByLabel){
            data.setSettleAvailable(convertSettleAvailable(orderInfoResp,repayPlanResponse.getCanPrepay()));
        }else {
            data.setSettleAvailable(convertSettleAvailable(repayPlanResponse.getCanPrepay()));
        }
        data.setRepaymentPlanList(repayPlanInfo);
        return data;

    }

    /**
     * 提前结清状态转换
     *
     * @param canPrepay
     * @return
     */
    private String convertSettleAvailable(Integer canPrepay) {
        if (canPrepay != null && canPrepay == 0) {
            // 支持提前结清标识
            return JingdongCommonConstant.EARLY_SETTLEMENT;
        }
        // 默认不支持
        return JingdongCommonConstant.NOT_EARLY_SETTLEMENT;
    }

    /**
     * 提前结清状态转换
     *
     * @param canPrepay
     * @return
     */
    private String convertSettleAvailable(OrderInfoResp orderInfoResp,Integer canPrepay) {
        // 查询订单是否支持提前结清的标签
        LendOrderLabel lendOrderLabel = lendOrderLabelWrapMapper.queryByOrderNoAndLabel(orderInfoResp.getOrderNo(), LendLabelEnum.SETTLE_ADVANCE.name());
        // 判断标签是否存在且状态为有效，以确定是否可以提前结清
        if(Objects.nonNull(lendOrderLabel) && LendLabelStatusEnum.EFFECTIVE.name().equals(lendOrderLabel.getStatus())){
            RepaymentCheckResp repaymentCheckResp = settleAdvanceHandlerService.repayCheck(orderInfoResp, JingdongSystemConstant.RouteName_Code);
            if(Objects.nonNull(repaymentCheckResp) && BooleanUtils.isTrue(repaymentCheckResp.isResult())){
                return JingdongCommonConstant.EARLY_SETTLEMENT;
            }
        }

        if(canPrepay != null && canPrepay == 0){
            RepaymentCheckResp repaymentCheckResp = settleAdvanceHandlerService.repayCheck(orderInfoResp, JingdongSystemConstant.RouteName_Code);
            return Objects.nonNull(repaymentCheckResp) && BooleanUtils.isTrue(repaymentCheckResp.isResult())?JingdongCommonConstant.EARLY_SETTLEMENT:JingdongCommonConstant.NOT_EARLY_SETTLEMENT;
        }

        // 默认不支持
        return JingdongCommonConstant.NOT_EARLY_SETTLEMENT;
    }


}
