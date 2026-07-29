package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.AmountInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayQueryRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class DidiRepayQueryConvert extends DidiGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiRepayQueryRequest didiRepayQueryRequest = JSON.parseObject(obj.toString(), DidiRepayQueryRequest.class);
        ValidateUtil.validate(didiRepayQueryRequest);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(didiRepayQueryRequest.getRepayOrderId(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("didiRepayQueryRequest", didiRepayQueryRequest);
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build();
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        DidiRepayQueryResponse didiRepayQueryResponse = DidiRepayQueryResponse.builder().build();
        DidiRepayQueryRequest didiRepayQueryRequest = (DidiRepayQueryRequest) HttpReqContextLocal.get().getArguments().get("didiRepayQueryRequest");
        didiRepayQueryResponse.setRepayOrderId(didiRepayQueryRequest.getRepayOrderId());
        didiRepayQueryResponse.setLoanOrderId(didiRepayQueryRequest.getLoanOrderId());
        didiRepayQueryResponse.setPayType(1);
        didiRepayQueryResponse.setPayChannel(1);
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.get().getArguments().get("serviceDataUserInfo");
        didiRepayQueryResponse.setPayChannelAccountId(userInfo.getDefaultRepayCard());

        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.get().getArguments().get("serviceDataRepayOrder");
        didiRepayQueryResponse.setLoanNumbers(repayOrder.getStages().replace("[", "").replace("]", ""));
        didiRepayQueryResponse.setRepayTime(DateUtil.convertStandardString(repayOrder.getCreatedAt()));
        didiRepayQueryResponse.setCutPeriodFlag(0);
        //由于滴滴2秒内就会轮询还款状态，所以未知状态返回为处理中
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())||RespChannelCoreCode.STATUS_U.getCode().equals(repayQueryResponse.getResult())) {
            didiRepayQueryResponse.setStatus(2);
        } else if (RespChannelCoreCode.STATUS_S.getCode().equals(repayQueryResponse.getResult())) {
            didiRepayQueryResponse.setStatus(1);
            didiRepayQueryResponse.setTranDate(DateUtil.formatDate(repayOrder.getUpdatedAt(), DateUtil.STANDARD_DATE_FORMAT));
            didiRepayQueryResponse.setTranSerNum(repayOrder.getInnerSerial());
            List<DidiRepayQueryResponse.RepayDetail> repayDetails = new ArrayList<>();
            didiRepayQueryResponse.setRepayDetails(repayDetails);
            List<OrderPlanResp> planRespList = (List<OrderPlanResp>) HttpReqContextLocal.get().getArguments().get("serviceDataPlan");
            AmountInfo totalAmountInfo = new AmountInfo();
            for (OrderPlanResp plan : planRespList) {
                DidiRepayQueryResponse.RepayDetail detail = new DidiRepayQueryResponse.RepayDetail();
                detail.setLoanNumber(plan.getStageNo());
                RepayApplyResultResp repayApplyResultResp = repayQueryResponse.getRepayApplyResultResp();
                if (repayApplyResultResp != null && CollectionUtils.isNotEmpty(repayApplyResultResp.getRepayDetailList())) {
                    //金额以入账金额为准
                    StagePlanVo repayDetail = repayQueryResponse.getRepayApplyResultResp().getRepayDetailList().stream().filter(repayDetailTemp -> plan.getStagePlanNo().equals(repayDetailTemp.getStagePlanNo())).findFirst().get();
                    if (repayDetail != null) {
                        detail.setRepayAmountInfo(
                                AmountInfo.builder()
                                        .totalAmount(repayDetail.getRepayAmount())
                                        .principal(repayDetail.getPrinciple())
                                        .interest(repayDetail.getFee())
                                        .principalPenalty(repayDetail.getLateFee() + repayDetail.getInterest())
                                        .guaranteeFee(repayDetail.getWarrantyFee())
                                        .advanceClearFee(repayDetail.getEarlySettleFee())
                                        .build()

                        );
                        totalAmountInfo.setTotalAmount(totalAmountInfo.getTotalAmount() + repayDetail.getRepayAmount());
                        totalAmountInfo.setPrincipal(totalAmountInfo.getPrincipal() + repayDetail.getPrinciple());
                        totalAmountInfo.setInterest(totalAmountInfo.getInterest() + repayDetail.getFee());
                        totalAmountInfo.setPrincipalPenalty(totalAmountInfo.getPrincipalPenalty() + repayDetail.getLateFee() + repayDetail.getInterest());
                        totalAmountInfo.setGuaranteeFee(totalAmountInfo.getGuaranteeFee() + repayDetail.getWarrantyFee());
                        totalAmountInfo.setAdvanceClearFee(totalAmountInfo.getAdvanceClearFee() + repayDetail.getEarlySettleFee());
                    }
                } else {
                    //如果还款结果没有存储主动拉取的还款结果，还是以前的逻辑
                    detail.setRepayAmountInfo(
                            AmountInfo.builder()
                                    .totalAmount(plan.getAmount())
                                    .principal(plan.getPrincipal())
                                    .interest(plan.getFee())
                                    .principalPenalty(plan.getLateFee() + plan.getInterest())
                                    .guaranteeFee(plan.getWarrantyFee())
                                    .advanceClearFee(plan.getPrepaymentFee())
                                    .build()

                    );
                    totalAmountInfo.setTotalAmount(totalAmountInfo.getTotalAmount() + plan.getAmount());
                    totalAmountInfo.setPrincipal(totalAmountInfo.getPrincipal() + plan.getPrincipal());
                    totalAmountInfo.setInterest(totalAmountInfo.getInterest() + plan.getFee());
                    totalAmountInfo.setPrincipalPenalty(totalAmountInfo.getPrincipalPenalty() + plan.getLateFee() + plan.getInterest());
                    totalAmountInfo.setGuaranteeFee(totalAmountInfo.getGuaranteeFee() + plan.getWarrantyFee());
                    totalAmountInfo.setAdvanceClearFee(totalAmountInfo.getAdvanceClearFee() + plan.getPrepaymentFee());
                }
                didiRepayQueryResponse.setTotalRepayAmountInfo(totalAmountInfo);
                detail.setPayPenalty(Long.valueOf(plan.getLateFee() + plan.getInterest()));
                detail.setPaidOff("PAY_OFF".equals(plan.getLendStatus()) ? 2 : 1);
                repayDetails.add(detail);
            }

        } else {
            didiRepayQueryResponse.setStatus(0);
            didiRepayQueryResponse.setMessage(repayQueryResponse.getReasonMsg());
            didiRepayQueryResponse.setCode("ZRR10");
        }
        return didiRepayQueryResponse;
    }

}
