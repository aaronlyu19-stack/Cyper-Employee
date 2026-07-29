package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.openapi.constant.xykd.RepayStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayResultNotify;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.RepayFieldHandleServiceImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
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
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class XykdRepayResultServiceImpl implements IRepayResultService {
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayFieldHandleServiceImpl repayFieldHandleService;
    @Autowired
    private XykdNotifyService notifyService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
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
            if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus()) ||
                    RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
                repayNotify(repayOrder, lendOrder, orderInfoResp);
            }
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
            }
        }
    }

    private void repayNotify(RepayOrder repayOrder, LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
        List<String> stagePlanNoList = repayApplyResultResp.getStagePlanItemList().stream()
                .map(StagePlanItemVo::getStagePlanNo)
                .collect(Collectors.toList());

        int repayAmount = orderInfoResp.getPlans().stream()
                .filter(e -> stagePlanNoList.contains(e.getStagePlanNo()))
                .mapToInt(OrderPlanResp::getAmount)
                .sum();

        List<String> successStagePlanNoList = repayApplyResultResp.getRepayDetailList().stream()
                .map(StagePlanVo::getStagePlanNo)
                .collect(Collectors.toList());

        String status = convertStatus(repayOrder, repayApplyResultResp,repayAmount);
        XykdRepayResultNotify xykdRepayResultNotify = XykdRepayResultNotify.builder()
                .xyUserId(repayOrder.getCuid())
                .loanOrderId(lendOrder.getSerial())
                .repaySource(1)
                .repayOrderId(repayOrder.getSerial())
                .repayNo(repayOrder.getSerial())
                .status(status)
                .msg(RepayStatus.SUCCESS.name().equals(status) ? "success" : repayOrder.getMessage())
                .repayAmount(repayApplyResultResp.getSuccessAmount() > 0 ? repayApplyResultResp.getSuccessAmount() : repayApplyResultResp.getRepayAmount())
                .build();
        List<Integer> stageNoList;
        if (repayApplyResultResp.getSuccessAmount() > 0) {
            stageNoList = orderInfoResp.getPlans().stream()
                    .filter(e -> successStagePlanNoList.contains(e.getStagePlanNo()))
                    .map(OrderPlanResp::getStageNo)
                    .collect(Collectors.toList());
        } else {
            stageNoList = orderInfoResp.getPlans().stream()
                    .filter(e -> stagePlanNoList.contains(e.getStagePlanNo()))
                    .map(OrderPlanResp::getStageNo)
                    .collect(Collectors.toList());
        }
        xykdRepayResultNotify.setRepayPeriods(StringUtils.join(stageNoList, ","));

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
        notifyService.notify(lendOrder.getChannel(), channelConfig.getChannelBaseConfig().getEgressAlias(), "repayResultNotify",
                channelConfig.getRepayConfig().getRepayResultNotify(), channelConfig.getChannelBaseConfig().getAppId(),
                xykdRepayResultNotify);
    }

    private String convertStatus(RepayOrder repayOrder, RepayApplyResultResp repayApplyResultResp,Integer repayAmount) {
        RepayFieldHandleVo repayFieldHandleVo = new RepayFieldHandleVo();
        repayFieldHandleVo.setStatus(repayOrder.getStatus());
        repayFieldHandleVo.setAmount(repayAmount);
        repayFieldHandleVo.setSuccessAmount(repayApplyResultResp.getSuccessAmount());
        return repayFieldHandleService.repayStatusConvert(repayFieldHandleVo);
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


}
