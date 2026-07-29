package cn.caijiajia.fundcore.service.fundcore.order;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingReExchangeContext;
import cn.caijiajia.fundcore.enums.BusinessTypeEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingReExchangeHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 胡彪
 * @date 2020-04-07
 */
@Service
@Slf4j
public class OrderStatusChangeService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ClearingReExchangeHandler clearingReExchangeHandler;

    public void compelFailOrders(List<String> orderNos) {

        if (CollectionUtils.isNotEmpty(orderNos)) {
            List<StageOrder> stageOrders = stageOrderService.queryOrders(orderNos);
            List<String> bizSerials = stageOrders.stream().map(StageOrder::getBizSerial).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(bizSerials)) {
                //结束业务流
                bizFlowService.endBizFlow(bizSerials);

                //更新transLog
                transLogService.updateTransLogFailByBizSerials(bizSerials, BusinessTypeEnum.ORDER_FAIL.name());
            }

            //更新订单状态fail
            StageOrder order = new StageOrder();
            order.setFundStatus(StageOrderStatus.FAILED.name());
            order.setHbStatus(StageOrderStatus.FAILED.name());
            stageOrderService.updateByStageOrderNos(order, orderNos);

            //更新分期计划
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoIn(orderNos).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            StagePlan stagePlan = new StagePlan();
            stagePlan.setHbStatus(StagePlanStatusEnum.FAIL.name());
            stagePlan.setFundStatus(StagePlanStatusEnum.FAIL.name());
            stagePlanService.updateStagePlanSelective(stagePlan, stagePlanExample);

            clearingReExchangeHandler.handle(ClearingReExchangeContext.builder().stageOrderNoList(Arrays.asList(order.getStageOrderNo())).bank(DbKeyThreadlocalStore.getBankThreadLocal()).build());
        }
    }
}
