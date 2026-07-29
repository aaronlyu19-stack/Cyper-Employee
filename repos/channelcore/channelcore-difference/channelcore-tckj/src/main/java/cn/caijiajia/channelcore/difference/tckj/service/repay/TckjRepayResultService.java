package cn.caijiajia.channelcore.difference.tckj.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayResultNotify;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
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

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class TckjRepayResultService implements IRepayResultService {
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private IUserService userService;
    @Resource
    private CommonService commonService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private TckjRepayPlanService tckjRepayPlanService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.TCKJ_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {

        TckjRepayResultNotify tckjRepayResultNotify = getTckjRepayResultNotify(repayOrder);
        //推送还款结果
        String channel = repayOrder.getChannel();
        commonService.egressPostForm(channel, "repayResultNotify", tckjRepayResultNotify, null,null);

        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());

        if (orderInfoResp != null) {
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
                // 推送订单状态
                tckjRepayPlanService.convertLoanStatusNotify(lendOrder);
            }
            // 推送还款计划
            tckjRepayPlanService.convertRepayPlanAndNotify(lendOrder, orderInfoResp);
        }

    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if(CollectionUtils.isNotEmpty(params.getOrderNos())){
            List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrdersByOrderNos(params.getOrderNos());
            if(CollectionUtils.isNotEmpty(repayOrderList)){
                for (RepayOrder repayOrder : repayOrderList) {
                    dealResult(repayOrder);
                }
            }
        }else{
            queryAndDeal(params, 0L,params.getStartTime(),params.getEndTime());
        }
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrders(params.getChannel(),
                RepayOrderStatusEnum.valueOf(params.getStatus()).name(),startTime,endTime,startId,params.getLimits());
        if(CollectionUtils.isNotEmpty(repayOrderList)){
            for (RepayOrder repayOrder : repayOrderList) {
                dealResult(repayOrder);
            }
            queryAndDeal(params, repayOrderList.get(repayOrderList.size()-1).getId(),startTime,endTime);
        }
    }

    private void dealResult(RepayOrder repayOrder) {
        try {
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.ASYN_HANDLE.getCode(),"Y");
            facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(),"JOB");
            bizFlowExeService.callBackBizFlow(repayOrder.getInnerSerial(),facts);
        }catch (Exception e){
            log.warn("RepayResultHandleJob erro {}",e.getMessage());
        }
    }

    private TckjRepayResultNotify getTckjRepayResultNotify(RepayOrder repayOrder) {

        if (repayOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }

        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrder.getCuid(), repayOrder.getChannel());
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }

        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        if (lendOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        List<Integer> stages = JSON.parseArray(repayOrder.getStages(), Integer.class);

        return TckjRepayResultNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .repayNo(Long.valueOf(repayOrder.getSerial()))
                .result(convertResult(repayOrder))
                .term(stages.size() > 1 ? -1 : stages.get(0))
                .finishTime(repayOrder.getUpdatedAt().getTime())
                .repayType(convertRepayType(repayOrder))
                .reason(repayOrder.getMessage())
                .build();
    }

    private Integer convertRepayType(RepayOrder repayOrder) {
        if(StringUtils.isBlank(repayOrder.getRepayType())){
            return 1;
        }
        RepayModeEnum repayMode = RepayModeEnum.valueOf(repayOrder.getRepayType());
        if (RepayModeEnum.PAYOFF.equals(repayMode)) {
            return 2;
        } else {
            return 1;
        }
    }

    private Integer convertResult(RepayOrder repayOrder) {
        RepayOrderStatusEnum repayOrderStatusEnum = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatusEnum) {
            case REPAY_SUCCESS:
                return 0;
            case REPAY_FAIL:
            case SUBMIT_FAIL:
                return 1;
            default:
                return 2;
        }

    }

}
