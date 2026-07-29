package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

/**
 * @author machi
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.XISHANG)
public class XishangSupportLendService implements SupportLendService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean supportLend(String bank, String uid) {

        //获取用户最早的一笔订单
        StageOrder order = stageOrderService.getLeastOrderByUid(uid);
        if (Objects.isNull(order)) {
            return true;
        }
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        //排序
        List<StagePlan> listPlans = plans.stream().sorted(Comparator.comparingInt(StagePlan::getStageNo)).collect(toList());
        StagePlan firstStage = listPlans.get(0);
        //未结清或者代偿，不允许放款
        boolean isMargin = firstStage.getIsMargin() != null && firstStage.getIsMargin();
        if (!StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(), firstStage.getHbStatus()) || isMargin) {
            return false;
        }

        //历史订单有无代偿记录，若有，不允许放款
        List<StageOrder> successStageOrders = stageOrderService.getSuccessStageOrderByUid(uid);
        for (StageOrder stageOrder : successStageOrders) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            List<StagePlan> collect = stagePlans.stream().filter(stagePlan -> stagePlan.getIsMargin() != null && stagePlan.getIsMargin()).collect(toList());
            if (!CollectionUtils.isEmpty(collect)) {
                return false;
            }
        }
        return true;
    }
}
