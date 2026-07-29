package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yqg.constants.repay.RepayOrderStatus;
import cn.caijiajia.channelcore.difference.yqg.constants.repay.RepayType;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayResultResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendResultService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class YqgRepayResultService implements IRepayResultService {
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private YqgNotifyService yqgNotifyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private YqgLendResultService yqgLendResultService;
    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(repayOrder.getChannel());
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
        //根据订单号获取还款计划信息
        if (Objects.nonNull(orderInfoResp)) {
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
            if (lendOrder == null) {
                throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            // 还款结果通知
            YqgRepayResultResponse repayResultNotify = this.getRepayResultNotify(repayOrder, lendOrder, orderInfoResp);
            yqgNotifyService.notify(channelConfig.getChannelBaseConfig().getEgressAlias(),channelConfig.getRepayConfig().getRepayResultNotify(),
                    channelConfig.getChannelBaseConfig().getAppId(), JSON.toJSONString(repayResultNotify));
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
                // 订单状态通知
                lendOrder = lendBasicService.queryBySerialAndChannel(lendOrder.getSerial(),lendOrder.getChannel());
                yqgLendResultService.convertLoanStatusNotify(lendOrder, channelConfig);
            }
            // 还款计划通知
            yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);
        }
    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrdersByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(repayOrderList)) {
                for (RepayOrder repayOrder : repayOrderList) {
                    dealResult(repayOrder);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrders(params.getChannel(),
                RepayOrderStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(repayOrderList)) {
            for (RepayOrder repayOrder : repayOrderList) {
                dealResult(repayOrder);
            }
            queryAndDeal(params, repayOrderList.get(repayOrderList.size() - 1).getId(), startTime, endTime);
        }
    }

    private void dealResult(RepayOrder repayOrder) {
        try {
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
            facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "JOB");
            bizFlowExeService.callBackBizFlow(repayOrder.getInnerSerial(), facts);
        } catch (Exception e) {
            log.warn("RepayResultHandleJob erro {}", e.getMessage());
        }
    }

    /**
     * 还款结果通知
     *
     * @param repayOrder
     * @param lendOrder
     * @return
     */
    private YqgRepayResultResponse getRepayResultNotify(RepayOrder repayOrder, LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        if (repayOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrder.getCuid(), repayOrder.getChannel());
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }

        RepayApplyResultResp repayApplyResultResp = StringUtils.isNotBlank(repayOrder.getResultInfo()) ?
                JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class) : null;
        RepaySubmitRequest repaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), RepaySubmitRequest.class);
        YqgRepayResultResponse yqgRepayResultResponse = YqgRepayResultResponse.builder()
                .orderNo(lendOrder.getSerial())
                .repayNo(repayOrder.getSerial())
                .agencyRepayNo(repayOrder.getSerial())
                .bankCard(repaySubmitRequest.getCardNo())
                .build();
        convertStatusAndType(yqgRepayResultResponse, repayOrder, repayApplyResultResp,orderInfoResp);
        if (RepayOrderStatus.PART_SUCCESS.getCode().equals(yqgRepayResultResponse.getStatus()) ||
                RepayOrderStatus.SUCCESS.getCode().equals(yqgRepayResultResponse.getStatus())) {
            assert repayApplyResultResp != null;
            convertRepayDetail(yqgRepayResultResponse, repayApplyResultResp, orderInfoResp);
        }
        return yqgRepayResultResponse;
    }

    public void convertRepayDetail(YqgRepayResultResponse yqgRepayResultResponse, RepayApplyResultResp repayApplyResultResp,
                                   OrderInfoResp orderInfoResp) {

        List<YqgRepayResultResponse.RepayDetail> repayDetails = Lists.newArrayList();
        Integer amount = 0;
        Integer principal = 0;
        Integer interest = 0;
        Integer serviceFee = 0;
        Integer overdueInterest = 0;
        Integer otherFee = 0;

        for (StagePlanVo stagePlanVo : repayApplyResultResp.getRepayDetailList()) {
            OrderPlanResp planResp = orderInfoResp.getPlans().stream()
                    .filter(e -> e.getStagePlanNo().equals(stagePlanVo.getStagePlanNo()))
                    .findFirst().orElse(null);
            assert planResp != null;
            repayDetails.add(YqgRepayResultResponse.RepayDetail.builder()
                    .periodNo(planResp.getStageNo())
                    .type(planResp.getAmount().equals(stagePlanVo.getRepayAmount()) ? 1 : 2)
                    .amount(stagePlanVo.getRepayAmount())
                    .principal(stagePlanVo.getPrinciple())
                    .interest(stagePlanVo.getFee())
                    .overdueInterest(stagePlanVo.getInterest())
                    .serviceFee(stagePlanVo.getWarrantyFee())
                    .otherFee(stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee())
                    .reduceFee(0)
                    .tag(0)
                    .remark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，其他费用%s元",
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getPrinciple(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getFee(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getWarrantyFee(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getInterest(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee(), true)))
                    .build());

            amount += stagePlanVo.getRepayAmount();
            principal += stagePlanVo.getPrinciple();
            interest += stagePlanVo.getFee();
            serviceFee += stagePlanVo.getWarrantyFee();
            overdueInterest += stagePlanVo.getInterest();
            otherFee += stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee();

        }

        yqgRepayResultResponse.setAmount(amount);
        yqgRepayResultResponse.setPrincipal(principal);
        yqgRepayResultResponse.setInterest(interest);
        yqgRepayResultResponse.setServiceFee(serviceFee);
        yqgRepayResultResponse.setOverdueInterest(overdueInterest);
        yqgRepayResultResponse.setOtherFee(otherFee);
        yqgRepayResultResponse.setSuccessTime(repayApplyResultResp.getUpdateAt().getTime());
        yqgRepayResultResponse.setReduceFee(0);
        yqgRepayResultResponse.setTag(0);
        yqgRepayResultResponse.setRepayDetails(repayDetails);
        yqgRepayResultResponse.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，其他费用%s元",
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getPrincipal(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getInterest(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getServiceFee(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getOverdueInterest(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getOtherFee(), true)));
    }

    public void convertStatusAndType(YqgRepayResultResponse yqgRepayResultResponse, RepayOrder repayOrder,
                                     RepayApplyResultResp repayApplyResultResp,OrderInfoResp orderInfoResp) {



        RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatus) {
            case REPAY_SUCCESS:
                int dueAmount= 0;
                if(Objects.nonNull(repayApplyResultResp)){
                    List<String> stagePlanNoList = repayApplyResultResp.getRepayDetailList().stream().map(StagePlanVo::getStagePlanNo).collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(stagePlanNoList)){
                        dueAmount = orderInfoResp.getPlans().stream()
                                .filter(planResp -> stagePlanNoList.contains(planResp.getStagePlanNo()))
                                .mapToInt(OrderPlanResp::getAmount)
                                .sum();
                    }
                }
                if(dueAmount > repayApplyResultResp.getSuccessAmount()){
                    yqgRepayResultResponse.setStatus(RepayOrderStatus.PART_SUCCESS.getCode());
                    yqgRepayResultResponse.setRemark(RepayOrderStatus.PART_SUCCESS.getDesc());
                }else{
                    yqgRepayResultResponse.setStatus(RepayOrderStatus.SUCCESS.getCode());
                    yqgRepayResultResponse.setRemark(RepayOrderStatus.SUCCESS.getDesc());
                }
                break;
            case SUBMIT_FAIL:
            case REPAY_FAIL:
                if (Objects.nonNull(repayApplyResultResp) && repayApplyResultResp.getSuccessAmount() > 0) {
                    yqgRepayResultResponse.setStatus(RepayOrderStatus.PART_SUCCESS.getCode());
                    yqgRepayResultResponse.setRemark(RepayOrderStatus.PART_SUCCESS.getDesc());
                } else {
                    yqgRepayResultResponse.setStatus(RepayOrderStatus.FAIL.getCode());
                    yqgRepayResultResponse.setRemark(RepayOrderStatus.FAIL.getDesc());
                }
                break;
            default:
                yqgRepayResultResponse.setStatus(RepayOrderStatus.PAYING.getCode());
                yqgRepayResultResponse.setRemark(RepayOrderStatus.PAYING.getDesc());
                break;
        }
        if(StringUtils.isBlank(repayOrder.getRepayType())){
            yqgRepayResultResponse.setType(RepayType.SINGLE.getCode());
        }else{
            RepayModeEnum repayModeEnum = RepayModeEnum.valueOf(repayOrder.getRepayType());
            switch (repayModeEnum) {
                case PAYOFF:
                    yqgRepayResultResponse.setType(RepayType.EARLY.getCode());
                    break;
                case SINGLE:
                    yqgRepayResultResponse.setType(RepayType.SINGLE.getCode());
                    break;
                case MULTI:
                    yqgRepayResultResponse.setType(RepayType.MULTIPLE.getCode());
                    break;
            }
        }
    }

}
