package cn.caijiajia.fundcore.service.fundcore.reexChange.impl;

import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeReq;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.bo.clearing.ClearingReExchangeContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingReExchangeHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reexChange.IOrderReexChangeService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 退汇默认流程，将订单置失败
 * <p>
 * Created by huangshimin on 2019-09-23.
 */
@Slf4j
@Service
public class DefaultOrderReexChangeService implements IOrderReexChangeService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ClearingReExchangeHandler clearingReExchangeHandler;

    @Override
    public OrderReexChangeBo orderReexChangeApply(OrderReexChangeReq reexChangeReq) {
        updateStageOrder2Failed(reexChangeReq);
        updateStagePlan2Failed(reexChangeReq);
        updateRepayPlan2Failed(reexChangeReq);
        updateTransLog2Failed(reexChangeReq);
        return OrderReexChangeBo.builder()
                .bank(reexChangeReq.getBank())
                .batchNo(reexChangeReq.getBatchNo())
                .orderNoList(reexChangeReq.getOrderNos())
                .msg("退汇处理成功")
                .reexChangeStatus(TransResultStatus.SUCCESS.name())
                .build();
    }

    private void updateRepayPlan2Failed(OrderReexChangeReq reexChangeReq) {
        clearingReExchangeHandler.handle(ClearingReExchangeContext.builder().stageOrderNoList(reexChangeReq.getOrderNos()).bank(reexChangeReq.getBank()).build());
    }

    @Override
    public List<OrderReexChangeBo> orderReexChangeQuery(OrderReexChangeReq reexChangeReq) {
        List<OrderReexChangeBo> orderReexChangeBos = new ArrayList<>();
        List<String> orderNos = reexChangeReq.getOrderNos();
        for (String orderNo : orderNos) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            if (stageOrder != null) {
                TransLog transLog = transLogService.selectTransLogByOrderNoAndTransType(orderNo, TransType.LEND.name());
                if (transLog != null) {
                    orderReexChangeBos.add(OrderReexChangeBo.builder()
                            .bank(stageOrder.getFund())
                            .msg(TransResultStatus.FAILED.name().equals(transLog.getResult()) ? "退汇成功" : "退汇处理中")
                            .reexChangeStatus(TransResultStatus.FAILED.name().equals(transLog.getResult()) ? TransResultStatus.SUCCESS.name() : TransResultStatus.UNKNOWN.name())
                            .orderNoList(Lists.newArrayList(orderNo))
                            .build());
                }
            }
        }
        return orderReexChangeBos;
    }

    private void updateTransLog2Failed(OrderReexChangeReq reexChangeReq) {
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.FAILED.name());
        updateLog.setMessage("退汇订单");
        transLogService.updateTransLogByTransTypeAndOrderNos(updateLog, TranType.LEND.toString(), reexChangeReq.getOrderNos());
    }

    /**
     * 这边区分一下，防止用户做了还款了或者资方已经代偿了，只改还呗状态是lending和资方状态是lending的
     * @param reexChangeReq
     */
    private void updateStagePlan2Failed(OrderReexChangeReq reexChangeReq) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andStageOrderNoIn(reexChangeReq.getOrderNos()).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updatePlan = new StagePlan();
        updatePlan.setHbStatus(TransResultStatus.FAILED.name());
        stagePlanService.updateByExampleSelective(updatePlan, stagePlanExample);
        stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andStageOrderNoIn(reexChangeReq.getOrderNos()).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        updatePlan = new StagePlan();
        updatePlan.setFundStatus(TransResultStatus.FAILED.name());
        stagePlanService.updateByExampleSelective(updatePlan, stagePlanExample);
    }

    private void updateStageOrder2Failed(OrderReexChangeReq reexChangeReq) {
        StageOrder updateOrder = new StageOrder();
        updateOrder.setHbStatus(TransResultStatus.FAILED.name());
        updateOrder.setFundStatus(TransResultStatus.FAILED.name());
        stageOrderService.updateByStageOrderNos(updateOrder, reexChangeReq.getOrderNos());
    }
}
