package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustRepayPlanResolveService implements IRepayPlanResolveService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<String> getStageOrder(Date date) {
        List<String> lendedStageOrder = getLendedStageOrder(date);
        List<String> repayStageOrder = getRepayStageOrder(date);
        if (!CollectionUtils.isEmpty(lendedStageOrder)) {
            lendedStageOrder.addAll(repayStageOrder);
            lendedStageOrder = lendedStageOrder.stream().distinct().collect(toList());
            return lendedStageOrder;
        }
        return repayStageOrder;
    }

    /**
     * 获取日期为date的放款订单的订单
     * @param date
     * @return
     */
    private List<String> getLendedStageOrder(Date date) {
        List<StageOrder> stageOrders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(date).withTimeAtStartOfDay().toDate());
        if (!CollectionUtils.isEmpty(stageOrders)) {
            return stageOrders.stream().map(StageOrder::getStageOrderNo).collect(toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取date日期内还款计划发生变化的订单
     * @param date
     * @return
     */
    private List<String> getRepayStageOrder(Date date) {


        List<StagePlan> stagePlans = stagePlanService.getPlansByHbStatusAndHbRepaidTimeBetween(StagePlanStatusEnum.PAY_OFF.name(), new DateTime(date).withTimeAtStartOfDay().toDate(), new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate());

        if (!CollectionUtils.isEmpty(stagePlans)) {
            return stagePlans.stream().map(StagePlan::getStageOrderNo).distinct().collect(toList());
        }
        return Lists.newArrayList();
    }
}
