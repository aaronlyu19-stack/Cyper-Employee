package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.bo.clearing.ClearingChangeSceneBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingReExchangeContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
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
public class ClearingReExchangeHandler extends AbstractClearingRepayHandler<ClearingReExchangeContext> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    @Override
    public void handle(ClearingReExchangeContext context) {
        try {
            if (!clearingCheckHelper.supportBank(context.getBank())) {
                return;
            }
            if (CollectionUtils.isEmpty(context.getStageOrderNoList())) {
                return;
            }
            for (String stageOrderNo : context.getStageOrderNoList()) {
                updateRepayPlan(stageOrderNo);
            }
        } catch (Exception e) {
            log.warn("二清处理退汇异常,{}", e, JSON.toJSONString(context));
        }
    }

    private void updateRepayPlan(String stageOrderNo) {

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(order.getId()));
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            log.info("二清数据未同步");
            return;
        }
        List<RepayPlanItemBo> updateRepayPlanItemBos = repayPlanItemBos.stream()
                .map(bo -> {
                    RepayPlanItemBo itemBo = new RepayPlanItemBo();
                    BeanUtils.copyProperties(bo, itemBo);
                    itemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                    itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                    return itemBo;
                })
                .collect(Collectors.toList());

        Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        clearingRepayRepository.updateRepayPlanByReExchange(updateRepayPlanItemBos, currRepayPlanItemBoMap);

    }

    @Override
    public String bizType() {
        return ClearingBizType.RE_EXCHANGE.name();
    }
}
