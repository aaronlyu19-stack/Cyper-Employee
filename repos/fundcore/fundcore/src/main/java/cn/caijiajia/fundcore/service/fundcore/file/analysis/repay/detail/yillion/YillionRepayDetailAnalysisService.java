package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.yillion;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * 还款详情分析
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 3:42 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION,supportBanks = BankEnum.YLYXBANK)
public class YillionRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    private static final String BANK_SPLIT_SYMBOL = "|";

    /**
     * acctDate	账务日期
     * billNo	借据号
     * transDate	交易日期
     * tranTime	交易时间
     * exTxnSeq	还款交易流水号
     * orderType	还款方式
     * termNo	还款期数号
     * schdPrin	应还本金
     * schdInt	应还利息
     * schdPen	应还罚息
     * transAmount	交易金额
     * paidPrin	本金发生额
     * paidInt	利息发生额
     * paidPen	罚息发生额
     *
     * @param bank                资方名称
     * @param stageOrderAndStages
     * @return
     */
    @Override
    public String analysis(String bank, String stageOrderAndStages) {// 拆解解析结果
        log.info("{}还款详情解析原始数据：{}", bank, stageOrderAndStages);
        List<String> stageOrderNos = Splitter.on(SPLIT_SYMBOL_1).splitToList(stageOrderAndStages);
        String stageOrderWithStages = stageOrderNos.get(0);
        // 最后一期还款计划
        Integer lastStageNo = Integer.valueOf(stageOrderNos.get(1));
        List<String> orderNoAndStage = Splitter.on(SPLIT_SYMBOL_2).splitToList(stageOrderWithStages);
        // 订单号
        String orderNo = orderNoAndStage.get(0);
        // 解析还款计划期号
        List<Integer> stageNos = orderNoAndStage.stream().filter(str -> !orderNo.equals(str)).map(Integer::valueOf).collect(toList());
        // 还款订单
        StageOrder order = stageOrderService.getStageOrderByOrderAndFund(orderNo, bank);
        // 还款计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByOrderNoAndStageNo(orderNo, stageNos, bank);

        Optional<StagePlan> stagePlanOptional = stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo().equals(lastStageNo)).findFirst();
        if (!stagePlanOptional.isPresent()) {
            log.warn(String.format("生成还款文件文本根据分期号[%s]未找到分期数据，bank=[%s]", stageOrderNos, bank));
            return "";
        }
        StagePlan lastStagePlan = stagePlanOptional.get();

        // 查询对应的transLog
        TransLogExample example = new TransLogExample();
        example.createCriteria().andTransTypeEqualTo(TransType.REPAY.name())
                .andStageOrderNoEqualTo(orderNo)
                .andResultEqualTo(TransResultStatus.SUCCESS.name());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        TransLog transLog = transLogs.stream()
                .filter(curTransLog -> {
                    return curTransLog.getEndStage() == lastStageNo ||
                            // 针对被拆分的情况
                            (curTransLog.getBeginStage() <= lastStageNo && curTransLog.getEndStage() >= lastStageNo);
                })
                .max(Comparator.comparing(TransLog::getCreatedAt))
                .orElse(null);
        if (transLog == null) {
            return "";
        }
        // 是否是提前结清
        boolean isAdvanceSettle = stagePlanService.settleAdvanceAfterRepayByHb(stagePlans);
        Integer repaidAmt = stagePlanService.getAmount(stagePlans,
                transLog.getSubTransType().equals(bank + "_" + TranType.OFFLINE_REPAY.toString()), isAdvanceSettle);
        String orderType = getOrderType(stagePlans);
        if (isAdvanceSettle) {
            Integer principal = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Math::addExact).get();
            return getRepayDetailStr(order, orderType, transLog,
                    // 默认传-1
                    -1,
                    String.valueOf(MoneyUtil.fen2Yuan(principal)),
                    String.valueOf(MoneyUtil.fen2Yuan(repaidAmt - principal)),
                    "0", String.valueOf(MoneyUtil.fen2Yuan(repaidAmt)), lastStagePlan);
        } else {
            return stageNos.stream()
                    .map(stageNo -> {
                        StagePlan stagePlan = stagePlans.stream()
                                .filter(tmp -> tmp.getStageNo() == stageNo)
                                .findAny()
                                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "还款计划未查到"));
                        String principal = getPrincipal(stagePlans, stageNo);
                        String interest = getInterest(stagePlans, repaidAmt, isFirstStage(stageNos, stageNo));
                        String damage = getDamage(stagePlans, stageNo);
                        String curStageRepayAmt = getRepaidAmt(stagePlans, stageNo, repaidAmt);
                        return getRepayDetailStr(order, orderType, transLog, stageNo, principal, interest, damage, curStageRepayAmt, stagePlan);
                    }).reduce(Joiner.on(CommonConstant.LINE_SEPERATOR)::join).get();
        }
    }

    /**
     * 设置字符串
     *
     * @param order
     * @param orderType
     * @param transLog
     * @param stageNo
     * @param principal
     * @param interest
     * @param damage
     * @param curStageRepayAmt
     * @return
     */
    private String getRepayDetailStr(StageOrder order, String orderType,
                                     TransLog transLog, Integer stageNo, String principal,
                                     String interest, String damage, String curStageRepayAmt,
                                     StagePlan stagePlan) {
        StringBuilder builder = new StringBuilder();
        String tradeDt = null;
        if (stageNo == -1 || stagePlan.getRepayDate().before(transLog.getCreatedAt())) {
            tradeDt = DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD);
        } else {
            tradeDt = DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD);
        }
        builder.append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append(BANK_SPLIT_SYMBOL)
                .append(order.getLoanReceiptNo()).append(BANK_SPLIT_SYMBOL)
                .append(tradeDt).append(BANK_SPLIT_SYMBOL)
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HHMMSS)).append(BANK_SPLIT_SYMBOL)
                .append(transLog.getBizSerial()).append(BANK_SPLIT_SYMBOL)
                .append(orderType).append(BANK_SPLIT_SYMBOL)
                .append(stageNo).append(BANK_SPLIT_SYMBOL)
                .append(principal).append(BANK_SPLIT_SYMBOL)
                .append(interest).append(BANK_SPLIT_SYMBOL)
                .append(damage).append(BANK_SPLIT_SYMBOL)
                .append(curStageRepayAmt).append(BANK_SPLIT_SYMBOL)
                .append(principal).append(BANK_SPLIT_SYMBOL)
                .append(interest).append(BANK_SPLIT_SYMBOL)
                .append(damage);
        return builder.toString();
    }

    /**
     * 判断是否为当前推送的第一期
     *
     * @param stageNos
     * @param stageNo
     * @return
     */
    private boolean isFirstStage(List<Integer> stageNos, Integer stageNo) {
        return stageNos.stream().mapToInt(Integer::intValue).min().getAsInt() == stageNo;
    }

    /**
     * 获取每期的还款金额
     *
     * @param stagePlans
     * @param stageNo
     * @param repaidAmt
     * @return
     */
    private String getRepaidAmt(List<StagePlan> stagePlans, Integer stageNo, Integer repaidAmt) {
        Integer finalRepaidAmt = 0;
        if (stagePlans.size() > 1) {
            Integer minStageNo = stagePlans.stream().map(StagePlan::getStageNo).min(Integer::compareTo).get();
            if (minStageNo == stageNo) {
                finalRepaidAmt = repaidAmt - stagePlans.stream()
                        .filter(stagePlan -> stagePlan.getStageNo() != minStageNo)
                        .map(StagePlan::getPrincipal).reduce(Math::addExact).get();
            } else {
                Map<Integer, StagePlan> stagePlanMaps = stagePlans.stream().collect(toMap(StagePlan::getStageNo, stagePlan -> stagePlan));
                finalRepaidAmt = stagePlanMaps.get(stageNo).getPrincipal();
            }
        } else {
            finalRepaidAmt = repaidAmt;
        }
        return MoneyUtil.fen2Yuan(finalRepaidAmt).toString();
    }


    /**
     * 还款方式
     *
     * @param stagePlans
     * @return
     */
    private String getOrderType(List<StagePlan> stagePlans) {
        return stagePlanService.settleAdvanceAfterRepayByHb(stagePlans) ? "ADV_SETTLE" :
                stagePlanService.isOverdueAfterRepay(stagePlans.get(0)) ? "REPAY_DEPOSIT" : "REPAY_CURR";
    }


    /**
     * 计算罚息
     *
     * @param stagePlans
     * @return
     */
    private String getDamage(List<StagePlan> stagePlans, Integer stageNo) {
        return MoneyUtil.fen2Yuan(stagePlans.stream()
                .filter(stagePlan -> stagePlan.getStageNo() == stageNo)
                .map(stagePlan -> stagePlan.getDamageFee() != null ? stagePlan.getDamageFee() : 0
                ).findAny().orElse(0)).toString();
    }

    /**
     * 计算利息
     *
     * @param stagePlans
     * @param amount
     * @return
     */
    private String getInterest(List<StagePlan> stagePlans, Integer amount, boolean isFirstStage) {
        return stagePlanService.settleAdvanceAfterRepayByHb(stagePlans) ?
                // 提前结清按照还款金额计算
                (isFirstStage ? MoneyUtil.fen2Yuan(Math.subtractExact(amount,
                        stagePlans.stream()
                                .map(StagePlan::getPrincipal)
                                .reduce(Math::addExact)
                                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "金额异常")))).toString() :
                        "0") :
                // 非提前结清按还款计划计算
                MoneyUtil.fen2Yuan(stagePlans.stream()
                        .map(StagePlan::getInterest)
                        .reduce(Math::addExact)
                        .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "金额异常"))
                ).toString();
    }

    /**
     * 计算本金
     *
     * @param stagePlans
     * @return
     */
    private String getPrincipal(List<StagePlan> stagePlans, Integer stageNo) {
        return MoneyUtil.fen2Yuan(stagePlans.stream()
                .filter(stagePlan -> stagePlan.getStageNo() == stageNo)
                .map(StagePlan::getPrincipal)
                .findAny()
                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "金额异常"))
        ).toString();
    }

}
