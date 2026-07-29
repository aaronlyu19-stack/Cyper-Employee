package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.bo.clearing.ClearingSparklingRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.FundCoreRepayPlanBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.constant.mq.RabbitProducerConstants;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearType;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/8/30
 * @desc sparkling还款结算
 **/
@Slf4j
@Service
public class RepaySparklingRepayPlanService extends AbstractSparklingRepayPlan implements ISparklingRepayPlanService {

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Resource(name = "rabbitTemplate")
    protected CjjRabbitTemplate rabbitTemplate;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public ClearType getType() {
        return ClearType.REPAY;
    }

    @Override
    public void saveRepayPlan(SparklingRepayPlanDto dto) {
        ClearingSparklingRepayPlanContext repayPlanContext = ClearingSparklingRepayPlanContext.builder()
                .repayPlanDto(dto)
                .build();
        checkRepaidEvent(dto);
        clearingRepayHandlerFactory.findHandler(ClearingBizType.SPARKLING_REPAY_PLAN).handle(repayPlanContext);
    }

    private void checkRepaidEvent(SparklingRepayPlanDto dto) {
        List<String> errorChecks = new ArrayList<>(5);
        if (StringUtils.isEmpty(dto.getDueLabel())) {
            errorChecks.add("应打标不能为空");
        }
        boolean anyMatch = dto.getAmountItemBos().stream().anyMatch(planAmountItemBo -> StringUtils.isEmpty(planAmountItemBo.getRepaidDate()));
        if (anyMatch) {
            errorChecks.add("应结日期不能为空");
        }
        if (errorChecks.size() > 0) {
            throw new RuntimeException(String.format("应结事件检查异常，原因：%s", JSON.toJSONString(errorChecks)));
        }
    }

    public void sendSettlementNotify(StageOrder stageOrder, RepayPlanItemBo origRepayPlan, RepayPlanItemBo currentRepayPlan) {

        try {
            int totalAmount = Optional.ofNullable(origRepayPlan.getActualRepaidTotalAmount()).orElse(0).intValue();
            int changeTotalAmount = Optional.ofNullable(currentRepayPlan.getActualRepaidTotalAmount()).orElse(0).intValue();

            if (changeTotalAmount <= 0 || StringUtils.isEmpty(currentRepayPlan.getLastActualRepaidDate())
                    || StringUtils.isEmpty(currentRepayPlan.getActualLabel())) {
                log.info("未符合应结规则，{},{},{},{}", changeTotalAmount, currentRepayPlan.getLastActualRepaidDate(), currentRepayPlan.getActualLabel(), origRepayPlan.getStagePlanNo());
                return;
            }
            if (totalAmount == changeTotalAmount && StringUtils.isNotBlank(origRepayPlan.getDueLabel())) {
                log.info("未符合应结规则，{},{},{}", changeTotalAmount, origRepayPlan.getDueLabel(), origRepayPlan.getStagePlanNo());
                return;
            }
            // 除了配置的资方外，如果是联合贷也发消息触发repayPlan的应结
            if (!clearingConfigs.getSupportSettlementMsgBanks().contains(stageOrder.getFund()) && !jointLoanService.isJointLoan(stageOrder.getStageOrderNo(), null)) {
                log.info("未符合应结规则，{},{}", stageOrder.getFund(), origRepayPlan.getStagePlanNo());
                return;
            }
            FundCoreRepayPlanBo fundCoreRepayPlanBo = FundCoreRepayPlanBo.builder()
                    .uid(stageOrder.getUid())
                    .stageOrderNo(origRepayPlan.getStageOrderNo())
                    .stagePlanNo(origRepayPlan.getStagePlanNo())
                    .stageNo(origRepayPlan.getStageNo())
                    .agreedRepayDate(origRepayPlan.getAgreedRepayDate())
                    .fund(origRepayPlan.getFund())
                    .assetId(origRepayPlan.getAssetId())
                    .actualRepaidPrincipal(currentRepayPlan.getActualRepaidPrincipal())
                    .actualRepaidInterest(currentRepayPlan.getActualRepaidInterest())
                    .actualRepaidCharge(currentRepayPlan.getActualRepaidCharge())
                    .actualRepaidPenalty(currentRepayPlan.getActualRepaidPenalty())
                    .actualRepaidBreachOverdue(currentRepayPlan.getActualRepaidBreachOverdue())
                    .actualRepaidBreachEarlySettle(currentRepayPlan.getActualRepaidBreachEarlySettle())
                    .actualRepaidFee(currentRepayPlan.getActualRepaidFee())
                    .actualRepaidTotalAmount(currentRepayPlan.getActualRepaidTotalAmount())
                    .actualLabel(currentRepayPlan.getActualLabel())
                    .lastActualRepaidDate(currentRepayPlan.getLastActualRepaidDate())
                    .beforeActualAmount(origRepayPlan.getActualRepaidTotalAmount())
                    .build();

            rabbitTemplate.convertAndSend(RabbitProducerConstants.EXCHANGE_FUNDCORE_CLEAR_ACTUAL_SETTLEMENT, null, fundCoreRepayPlanBo);
        } catch (Exception e) {
            log.warn("还款对账，Failed to send msg into queue: " + JSON.toJSONString(currentRepayPlan), e);
        }

    }
}
