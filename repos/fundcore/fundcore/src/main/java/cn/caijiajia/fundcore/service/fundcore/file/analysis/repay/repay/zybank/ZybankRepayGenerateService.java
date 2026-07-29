package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.zybank;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;

/**
 * 中原银行还款数据生成
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYBANK)
public class ZybankRepayGenerateService extends AbstractRepayAnalysisService {

    private static final String BANK_SPLIT_SYMBOL = "|";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected TransLogMapper transLogMapper;

    /**
     * @param bank          资方名称
     * @param stagePlanInfo 还款计划信息
     * @return 借据号|放款日期|机构名称|应还款日|应还款金额|应还本金|应还利息|实际还款金额|是否代偿|代偿日期|实际还款日|全部结清日|期数
     */
    @Override
    public String analysis(String bank, String stagePlanInfo) {
        log.info("{}还款详情原始数据：{}", bank, stagePlanInfo);
        // 拆解解析结果
        List<String> orderAndStage = Splitter.on(SPLIT_SYMBOL_1).splitToList(stagePlanInfo);
        // 订单号
        String stageOrderNo = orderAndStage.get(0);
        // 期数
        Integer stageNo = Integer.valueOf(orderAndStage.get(1));
        // 订单详情
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null || order == null) {
            log.info("{}还款计划或订单不存在", stageOrderNo);
            return null;
        }
        // 是否代偿
        String isMargin = "N";
        // 代偿日期
        String marginDate = "";
        // 结清日期
        String settleUpAt = "";
        // 实际还款日期
        String hbRepaidTime = "";
        // 实际还款金额
        Integer actualAmount = null;
        if (stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) {
            isMargin = "Y";
            marginDate = DateUtils.dateToString(stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD);
        }
        if (order.getSettleUpAt() != null) {
            settleUpAt = DateUtils.dateToString(order.getSettleUpAt(), DateStyle.YYYY_MM_DD);
        }
        if (stagePlan.getHbRepaidTime() != null) {
            hbRepaidTime = DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD);
        }
        if (stagePlan.getActualAmount() == null) {
            actualAmount = getActualAmount(order, stagePlan);
        } else {
            actualAmount = stagePlan.getActualAmount();
        }
        StringBuilder sb = new StringBuilder();
        //借据号|放款日期|机构名称|应还款日|应还款金额|应还本金|应还利息|实际还款金额|是否代偿|代偿日期|实际还款日|全部结清日|期数
        sb.append(order.getLoanReceiptNo()).append(BANK_SPLIT_SYMBOL)
                .append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD)).append(BANK_SPLIT_SYMBOL)
                .append("HB").append(BANK_SPLIT_SYMBOL)
                .append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD)).append(BANK_SPLIT_SYMBOL)
                .append(MoneyUtil.fen2Yuan(stagePlan.getTotalAmount())).append(BANK_SPLIT_SYMBOL)
                .append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append(BANK_SPLIT_SYMBOL)
                .append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(BANK_SPLIT_SYMBOL)
                .append(actualAmount != null ? MoneyUtil.fen2Yuan(actualAmount) : "").append(BANK_SPLIT_SYMBOL)
                .append(isMargin).append(BANK_SPLIT_SYMBOL)
                .append(marginDate).append(BANK_SPLIT_SYMBOL)
                .append(hbRepaidTime).append(BANK_SPLIT_SYMBOL)
                .append(settleUpAt).append(BANK_SPLIT_SYMBOL)
                .append(stagePlan.getStageNo());
        return sb.toString();
    }

    private Integer getActualAmount(StageOrder order, StagePlan stagePlan) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }

        TransLog transLogSettlement = getTransLogCaseSettlementInAdvance(transLogs, stagePlan);
        if (transLogSettlement != null) {
            if (stagePlan.getStageNo().equals(order.getTotalStage())) {
                List<StagePlan> stagePlans = stagePlanService.getStagePlansBetween(order.getStageOrderNo(), transLogSettlement.getBeginStage(), transLogSettlement.getEndStage());
                int principalSum = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum() - stagePlan.getPrincipal();
                if (transLogSettlement.getAmount() > principalSum) {
                    return transLogSettlement.getAmount() - principalSum;
                }
            } else {
                return stagePlan.getPrincipal();
            }
        } else {
            TransLog transLog = getTransLogCaseNormal(transLogs, stagePlan);
            if(transLog!=null) {
                return transLog.getAmount();
            }
        }
        return null;
    }

    public TransLog getTransLogCaseSettlementInAdvance(List<TransLog> transLogs, StagePlan stagePlan) {
        Optional<TransLog> transLogOptional = transLogs.stream()
                .filter(transLog -> !transLog.getBeginStage().equals(transLog.getEndStage()) && stagePlan.getStageNo().compareTo(transLog.getBeginStage()) >= 0).findAny();
        if (!transLogOptional.isPresent()) {
            log.info("{}非结清订单！", stagePlan.getStagePlanNo());
            return null;
        }
        return transLogOptional.get();
    }

    public TransLog getTransLogCaseNormal(List<TransLog> transLogs, StagePlan stagePlan) {
        Optional<TransLog> transLogOptional = transLogs.stream()
                .filter(transLog -> transLog.getBeginStage().equals(transLog.getEndStage()) && transLog.getBeginStage().equals(stagePlan.getStageNo()))
                .findAny();
        if (!transLogOptional.isPresent()) {
            log.info("{}未查询到订单！", stagePlan.getStagePlanNo());
            return null;
        }
        return transLogOptional.get();
    }
}
