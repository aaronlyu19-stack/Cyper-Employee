package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayTrialRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayTrialResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;

@Slf4j
@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class JingdongRepayTrialConvert extends JingdongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepayTrialRequest jingdongRepayTrialRequest = JSON.parseObject(obj.toString(), JingdongRepayTrialRequest.class);
        ValidateUtil.validate(jingdongRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(jingdongRepayTrialRequest.getPaymentNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        String period=jingdongRepayTrialRequest.getPeriod();
        if("9999".equals(jingdongRepayTrialRequest.getPeriod())){
            period="all";
        }
        HttpReqContextLocal.getArgs().put("paymentNo",jingdongRepayTrialRequest.getPaymentNo());
        return RepayTrialRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(jingdongRepayTrialRequest.getPaymentNo())
                .periodNos(period)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayTrialResponse((RepayTrialResponse) obj);
    }

    private JingdongRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
//        RepayTrialResp repayTrialResp = (RepayTrialResp) HttpReqContextLocal.get().getArguments().get("repayTrialData");
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan");

//        //实际应还本金
//        Integer realPrincipalAmount=0;
//
//        //实际应还利息
//        Integer realInterestAmount=0;
//
//        //实际应还担保服务费
//        Integer realPoundageAmount=0;
//
//        //实际应还罚息
//        Integer realPunishAmount=0;
//
//        //实际应还违约金
//        Integer realLiquidatedDamages=0;
//
//        //实际应还复息金额
//        Integer realRepeatInterest=0;
//
//        //实际应还保险费
//        Integer realInsuranceAmt=0;
//
//        //实际应还担保费
//        Integer realGuaranteeAmt=0;

        //剩余应还总金额
        Integer surplusTotalAmount=0;

        //剩余应还本金
        Integer surplusPrincipalAmount=0;

        //剩余应还利息
        Integer surplusInterestAmount=0;

        //剩余应还担保服务费
        Integer surplusPoundageAmount=0;

        //剩余应还罚息
        Integer surplusPunishAmount=0;

        if (CollectionUtils.isNotEmpty(orderInfoResp.getPlans())) {
            for (OrderPlanResp orderInfoRespPlan : orderInfoResp.getPlans()) {
                surplusTotalAmount+=orderInfoRespPlan.getLeftAmount();
                surplusPrincipalAmount+=orderInfoRespPlan.getLeftPrincipal();
                surplusInterestAmount+=orderInfoRespPlan.getLeftFee();
                surplusPoundageAmount+=orderInfoRespPlan.getLeftWarrantyFee();
                surplusPunishAmount+=orderInfoRespPlan.getLeftInterest();
            }
        }

        JingdongRepayTrialResponse data =JingdongRepayTrialResponse.builder().build();
        data.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        data.setPaymentNo((String) HttpReqContextLocal.getArgs().get("paymentNo"));
        data.setMhtRepaymentDate(DateUtil.convertSimpleDateString(DateUtil.getNewDate())) ;
        data.setRealTotalAmount(response.getAmount());
        data.setRealPrincipalAmount(response.getPrincipal());
        data.setRealInterestAmount(response.getFee());
        data.setRealPoundageAmount(0);
        data.setRealPunishAmount(response.getLateFee());
        data.setRealLiquidatedDamages(response.getPrepaymentFee());
        data.setRealRepeatInterest(0);
        data.setRealInsuranceAmt(0);
        data.setRealGuaranteeAmt(response.getWarrantyFee());

        data.setSurplusTotalAmount(surplusTotalAmount);
        data.setSurplusPrincipalAmount(surplusPrincipalAmount);
        data.setSurplusInterestAmount(surplusInterestAmount);
        data.setSurplusPoundageAmount(0);
        data.setSurplusPunishAmount(surplusPunishAmount);
        data.setDivisionAccountList(new ArrayList<>());
        return data;
    }

}
