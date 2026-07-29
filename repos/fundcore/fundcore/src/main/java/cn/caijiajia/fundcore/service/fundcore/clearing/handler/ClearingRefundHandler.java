package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRefundContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Component
public class ClearingRefundHandler extends AbstractClearingRepayHandler<ClearingRefundContext> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    @Override
    public void handle(ClearingRefundContext context) {
        try {
            if (!clearingCheckHelper.supportBank(context.getBank())) {
                return;
            }
            if(StringUtils.isBlank(context.getStageOrderNo())) {
                return;
            }
            updateRepayPlan(context);
        } catch (Exception e) {
            log.warn("二清处理资方退单异常,{}", e, JSON.toJSONString(context));
        }
    }

    private void updateRepayPlan(ClearingRefundContext context) {

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(context.getStageOrderNo());
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(order.getId()));
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            log.info("二清数据未同步");
            return;
        }
        List<RepayPlanItemBo> updateRepayPlanItemBos = repayPlanItemBos.stream()
                .map(bo -> {
                    RepayPlanItemBo itemBo = new RepayPlanItemBo();
                    BeanUtils.copyProperties(bo, itemBo);
                    //更新首期
                    if (itemBo.getStageNo() == 1) {
                        itemBo.setActualLabel("benefit");
                        itemBo.setDuePrincipal(itemBo.getDuePrincipal());
                        itemBo.setDueInterest(0);
                        itemBo.setDueFee(context.getServiceFee());
                        itemBo.setDueTotalAmount(itemBo.getDuePrincipal() + context.getServiceFee());
                        itemBo.setActualRepaidPrincipal(itemBo.getOrigDuePrincipal());
                        itemBo.setActualRepaidInterest(0);
                        itemBo.setActualRepaidFee(context.getServiceFee());
                        itemBo.setActualRepaidTotalAmount(itemBo.getOrigDuePrincipal() + context.getServiceFee());
                        itemBo.setUnpaidPrincipal(itemBo.getDuePrincipal() - itemBo.getActualRepaidPrincipal());
                        itemBo.setUnpaidInterest(itemBo.getDueInterest() - itemBo.getActualRepaidInterest());
                        itemBo.setUnpaidFee(itemBo.getDueFee() - itemBo.getActualRepaidFee());
                        itemBo.setUnpaidTotalAmount(itemBo.getDueTotalAmount() - itemBo.getActualRepaidTotalAmount());
                        itemBo.setFundRepaidTime(context.getOrderDate());
                        itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                    }else{
                        itemBo.setActualLabel("benefit");
                        itemBo.setDuePrincipal(itemBo.getDuePrincipal());
                        itemBo.setDueInterest(0);
                        itemBo.setDueTotalAmount(itemBo.getDuePrincipal());
                        itemBo.setActualRepaidPrincipal(itemBo.getOrigDuePrincipal());
                        itemBo.setActualRepaidInterest(0);
                        itemBo.setActualRepaidTotalAmount(itemBo.getOrigDuePrincipal());
                        itemBo.setUnpaidPrincipal(itemBo.getDuePrincipal() - itemBo.getActualRepaidPrincipal());
                        itemBo.setUnpaidInterest(itemBo.getDueInterest() - itemBo.getActualRepaidInterest());
                        itemBo.setUnpaidTotalAmount(itemBo.getDueTotalAmount() - itemBo.getActualRepaidTotalAmount());
                        itemBo.setFundRepaidTime(context.getOrderDate());
                        itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                    }
                    return itemBo;
                })
                .collect(Collectors.toList());

        Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        clearingRepayRepository.updateRepayPlanByReFund(updateRepayPlanItemBos,currRepayPlanItemBoMap);
    }


    @Override
    public String bizType() {
        return ClearingBizType.RE_FUND.name();
    }
}
