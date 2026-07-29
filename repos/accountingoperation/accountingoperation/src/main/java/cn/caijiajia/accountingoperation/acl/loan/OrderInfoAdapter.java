package cn.caijiajia.accountingoperation.acl.loan;

import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

@UtilityClass
class OrderInfoAdapter {

    public StageOrder toStageOrder(OrderInfo orderInfo) {
        StageOrder stageOrder = new StageOrder();
        BeanCopyUtil.copy(orderInfo, stageOrder);

        stageOrder.setStatus(toLendStatus(orderInfo.getLendStatus()));
        stageOrder.setProductId(orderInfo.getSnapshot().getProductId());
        stageOrder.setGroupId(orderInfo.getSnapshot().getGroupId());

        if (orderInfo.getPlanInfoList() != null) {
            List<StagePlan> stagePlans = orderInfo.getPlanInfoList().stream()
                    .map(planInfo -> {
                        StagePlan stagePlan = new StagePlan();
                        stagePlan.setStagePlanNo(planInfo.getStagePlanNo());
                        stagePlan.setLeftFee(planInfo.getLeftFee());
                        return stagePlan;
                    })
                    .collect(Collectors.toList());
            stageOrder.setStagePlans(stagePlans);
        }

        return stageOrder;
    }

    public StageOrder.LendStatus toLendStatus(String lendStatusString) {
        StageOrder.LendStatus lendStatus;
        try {
            lendStatus = StageOrder.LendStatus.valueOf(lendStatusString);
        } catch (IllegalArgumentException e) {
            lendStatus = StageOrder.LendStatus.UNKNOWN;
        }
        return lendStatus;
    }
}
