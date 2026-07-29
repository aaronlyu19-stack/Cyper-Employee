package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清还款对账解析器的 公共抽象类
 **/
@Slf4j
public abstract class AbstractClearingRepayReconProcessor implements IClearingRepayReconProcessor {

    @Autowired
    protected ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    protected StagePlanService stagePlanService;

    protected void reconHandle(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        try {
            // 对账状态不为success 不计入二清信息
            if (!TransResultStatus.SUCCESS.toString().equals(repayReconInfo.getTransStatus().name())) {
                return;
            }
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_RECON)
                    .handle(buildContext(repayReconInfo, context));
        } catch (Exception e) {
            log.warn("二清，接受对账文件处理异常 ", e);
        }
    }

    protected ClearingRepayReconContext buildContext(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        ClearingRepayReconBo clearingRepayReconBo = buildBo(repayReconInfo,context);
        return ClearingRepayReconContext.builder()
                .clearingRepayReconBo(clearingRepayReconBo)
                .ifAccum(context.isIfAccum())
                .build();
    }

    protected ClearingRepayReconBo buildBo(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        ClearingRepayReconBo clearingRepayReconBo = ClearingRepayReconBo.builder()
                .transId(repayReconInfo.getTransId())
                .repayNo(repayReconInfo.getRepayNo())
                .transDate(getRepaidDate(repayReconInfo.getTransDate()))
                .stage(repayReconInfo.getStage())
                .stageOrder(repayReconInfo.getStageOrder())
                .actualLabel(repayReconInfo.getActualLabel())
                .fundStatus(ClearingRepayPlanStatusEnum.planStatus2ClearingStatus(context.getFundStatus()))
                .build();

        if (repayReconInfo.getActualRepaidTotalAmount() == null) {
            repayReconInfo.setActualRepaidTotalAmount(IntegerMathUtil.add(
                    repayReconInfo.getActualRepaidPrincipal(),
                    repayReconInfo.getActualRepaidInterest(),
                    repayReconInfo.getActualRepaidCharge(),
                    repayReconInfo.getActualRepaidFee(),
                    repayReconInfo.getActualRepaidPenalty(),
                    repayReconInfo.getActualRepaidBreachOverdue(),
                    repayReconInfo.getActualRepaidBreachEarlySettle()
            ));
        }
        // 交易金额项 实结
        RepayPlanAmountItemBo repayPlanAmountItemBo = RepayPlanAmountItemBo.builder()
                .principal(repayReconInfo.getActualRepaidPrincipal())
                .interest(Optional.ofNullable(repayReconInfo.getActualRepaidInterest()).orElse(0))
                .charge(Optional.ofNullable(repayReconInfo.getActualRepaidCharge()).orElse(0))
                .fee(Optional.ofNullable(repayReconInfo.getActualRepaidFee()).orElse(0))
                .penalty(Optional.ofNullable(repayReconInfo.getActualRepaidPenalty()).orElse(0))
                .breachOverdue(Optional.ofNullable(repayReconInfo.getActualRepaidBreachOverdue()).orElse(0))
                .breachEarlySettle(Optional.ofNullable(repayReconInfo.getActualRepaidBreachEarlySettle()).orElse(0))
                .reduAmount(repayReconInfo.getReduAmount())
                .totalAmount(repayReconInfo.getActualRepaidTotalAmount())
                .build();

        clearingRepayReconBo.setRepayPlanAmountItem(repayPlanAmountItemBo);
        log.info("对账数据转换,后：{}", JSON.toJSONString(clearingRepayReconBo));
        return clearingRepayReconBo;
    }

    protected Date getRepaidDate(String dateStr) {
        try {
            return Optional.ofNullable(DateUtils.stringToDate(dateStr, DateStyle.YYYYMMDD))
                    .orElse(DateUtils.stringToDate(dateStr));
        } catch (Exception var2) {
            return null;
        }
    }


}
