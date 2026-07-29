package cn.caijiajia.channelcore.difference.zhongan.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayTrialRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayTrialResponse;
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
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class ZhonganRepayTrialConvert extends ZhonganGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganRepayTrialRequest zhonganRepayTrialRequest = JSON.parseObject(obj.toString(), ZhonganRepayTrialRequest.class);
        ValidateUtil.validate(zhonganRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(zhonganRepayTrialRequest.getLoanOuterNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(zhonganRepayTrialRequest.getLoanOuterNo())
                .periodNos(CollectionUtils.isNotEmpty(zhonganRepayTrialRequest.getInstallmentNos()) && zhonganRepayTrialRequest.getInstallmentNos().size() > 1 ? "all" : String.valueOf(zhonganRepayTrialRequest.getInstallmentNos().get(0)))
                .build();
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        ZhonganRepayTrialResponse zhonganRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(zhonganRepayTrialResponse);
        return zhonganResponseBody;
    }

    private ZhonganRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        ZhonganRepayTrialResponse zhonganResponse = new ZhonganRepayTrialResponse();
        RepayTrialResp repayTrialResp = (RepayTrialResp) HttpReqContextLocal.get().getArguments().get("repayTrialData");
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan");
        zhonganResponse.setRepayTrialDate(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_FORMAT));
        zhonganResponse.setRepayAmount(response.getAmount());
        zhonganResponse.setSumNeedRepayPrincipal(response.getPrincipal());
        zhonganResponse.setSumNeedRepayInterest(response.getFee());
        zhonganResponse.setSumNeedRepayCharge(response.getWarrantyFee());
        zhonganResponse.setSumNeedRepayPenalty(response.getLateFee() + response.getInterest());
        zhonganResponse.setRepayType(CollectionUtils.isNotEmpty(repayTrialResp.getPlanRepayTrialList()) && repayTrialResp.getPlanRepayTrialList().size() > 1 ? "3" : "1");
        List<ZhonganRepayTrialResponse.RepayPlanTrial> repayPlanTrial = new ArrayList<>();
        zhonganResponse.setRepayPlanTrial(repayPlanTrial);
        if (CollectionUtils.isNotEmpty(repayTrialResp.getPlanRepayTrialList())) {
            for (RepayTrialResp.StageRepayTrial stageRepayTrial : repayTrialResp.getPlanRepayTrialList()) {
                ZhonganRepayTrialResponse.RepayPlanTrial zhonganRepayPlanTrial = ZhonganRepayTrialResponse.RepayPlanTrial.builder().build();
                List<OrderPlanResp> orderPlanResps = orderInfoResp.getPlans().stream()
                        .filter(orderPlanResp1 -> orderPlanResp1.getStagePlanNo().equals(stageRepayTrial.getStagePlanNo())).collect(Collectors.toList());
                zhonganRepayPlanTrial.setPrincipal(this.transNumber(stageRepayTrial.getPrincipal()));
                zhonganRepayPlanTrial.setNeedPrincipal(this.transNumber(stageRepayTrial.getPrincipal()));
                zhonganRepayPlanTrial.setRapaidPrincipal(this.transNumber(stageRepayTrial.getOriginPrincipal()) - this.transNumber(stageRepayTrial.getPrincipal()));
                zhonganRepayPlanTrial.setCharge(this.transNumber(stageRepayTrial.getWarrantyFee()));
                zhonganRepayPlanTrial.setNeedCharge(this.transNumber(stageRepayTrial.getWarrantyFee()));
                zhonganRepayPlanTrial.setRapaidCharge(this.transNumber(stageRepayTrial.getOriginWarrantyFee()) - this.transNumber(stageRepayTrial.getWarrantyFee()));
                zhonganRepayPlanTrial.setInterest(this.transNumber(stageRepayTrial.getFee()));
                zhonganRepayPlanTrial.setNeedInterest(this.transNumber(stageRepayTrial.getFee()));
                zhonganRepayPlanTrial.setRapaidInterest(this.transNumber(stageRepayTrial.getOriginFee()) - this.transNumber(stageRepayTrial.getFee()));
                zhonganRepayPlanTrial.setPenalty(this.transNumber(stageRepayTrial.getInterest()) + this.transNumber(stageRepayTrial.getLateFee()));
                zhonganRepayPlanTrial.setNeedPenalty(this.transNumber(stageRepayTrial.getInterest()) + this.transNumber(stageRepayTrial.getLateFee()));
                zhonganRepayPlanTrial.setRapaidPenalty(this.transNumber(stageRepayTrial.getOriginInterest()) + this.transNumber(stageRepayTrial.getOriginLateFee()) - this.transNumber(stageRepayTrial.getInterest()) - this.transNumber(stageRepayTrial.getLateFee()));
                zhonganRepayPlanTrial.setEarlyRepayBreach(this.transNumber(stageRepayTrial.getEarlySettleFee()));
                zhonganRepayPlanTrial.setNeedEarlyRepayBreach(this.transNumber(stageRepayTrial.getEarlySettleFee()));
                zhonganRepayPlanTrial.setInstallmentNo(stageRepayTrial.getStageNo());
                if(CollectionUtils.isNotEmpty(orderPlanResps)){
                    OrderPlanResp orderPlanResp=orderPlanResps.get(0);
                    zhonganRepayPlanTrial.setAgreedRepayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                    zhonganRepayPlanTrial.setForbidEarlyRepayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                    //如果分期存在逾期，还款方式返回为逾期还款
                    if (!"M0".equals(orderPlanResp.getExceedStatus())) {
                        zhonganResponse.setRepayType("4");
                    }
                }

                repayPlanTrial.add(zhonganRepayPlanTrial);
            }


        }

        return zhonganResponse;
    }

    private int transNumber(Integer number){
        return number==null?0:number;
    }

}
