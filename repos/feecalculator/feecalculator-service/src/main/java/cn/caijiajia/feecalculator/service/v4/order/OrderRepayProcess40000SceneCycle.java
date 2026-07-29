package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingValidationService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:循环处理
 *
 * @author 1+7
 * @date 2024/4/8 5:50 PM
 */
@Component("order40000SceneCycle")
@Slf4j
public class OrderRepayProcess40000SceneCycle extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private RepaySparkingValidationService repayValidationService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> processContext, OrderRepayBizFlowContextV4 contextV4) {
        int index = contextV4.getRepaySceneIndex();

        Map<RepaySceneEnum, List<OrderInfoBo>> orderInfoMapByScene = contextV4.getOrderInfoMapByScene();
        int size = orderInfoMapByScene.size();

        List<RepaySceneEnum> repaySceneSortList = orderInfoMapByScene.keySet().stream()
                .sorted(Comparator.comparingInt(RepaySceneEnum::getOrder))
                .collect(Collectors.toList());
        if (index < size) {
            RepaySceneEnum repayScene = repaySceneSortList.get(index);
            log.info("按还款场景循环试算,本次执行{},index:{}，总还场景：{}", repaySceneSortList,index, repayScene);
            List<OrderInfoBo> thisOrderInfoBos = orderInfoMapByScene.get(repayScene);
            // 和上次试算结果合并
            mergeLastOrder(contextV4.getThisRepayOrders(), thisOrderInfoBos);
            contextV4.setThisRepayOrders(thisOrderInfoBos);
            contextV4.setThisRepaySceneEnum(repayScene);
            contextV4.setRepaySceneIndex(++index);
            processContext.getFacts().put(Constants.CYCLE_TRIAL_BY_SCENE, Boolean.TRUE);
        } else {
            processContext.getFacts().put(Constants.CYCLE_TRIAL_BY_SCENE, Boolean.FALSE);
            // 循环结束后，最终结果校验
            repayValidationService.validateIncomeResult(contextV4.getRepaymentTrialRespV3().getRepaymentDetailByDeducts(), contextV4.getInitTrialDeducts(), contextV4.getRepaymentTrialReqV3().getTrialScene());

        }
        return createSuccessProcessResult();
    }

    /**
     * 和上次试算结果合并
     * 合并字段
     * - 结息时间
     * @param lastOrderInfoBos
     * @param thisOrderInfoBos
     */
    private static void mergeLastOrder(List<OrderInfoBo> lastOrderInfoBos, List<OrderInfoBo> thisOrderInfoBos) {
        // 上一次试算结果赋值本次试算请求
        if (CollectionUtils.isNotEmpty(lastOrderInfoBos)) {
            thisOrderInfoBos.forEach(orderInfoBo -> lastOrderInfoBos.stream()
                    .filter(lastOrder -> lastOrder.getOrderNo().equals(orderInfoBo.getOrderNo()))
                    .findAny().ifPresent(lastOrderInfo -> orderInfoBo.setLastSettleDate(lastOrderInfo.getLastSettleDate())));
        }
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_40000_SCENE_CYCLE.getDesc();
    }
}
