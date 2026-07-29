package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.yillion;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;
import static java.util.stream.Collectors.toList;

/**
 * 解析亿联还款内容
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 1:52 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION,supportBanks = BankEnum.YLYXBANK)
public class YillionRepayInfoAnalysisService extends AbstractRepayAnalysisService {

    private static final String BANK_SPLIT_SYMBOL = "|";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogMapper transLogMapper;

    /**
     * acctDate	账务日期	N
     * billNo	借据号	N
     * transDate	交易日期	N
     * tranTime	交易时间	N
     * deductDate	扣款日期	N
     * deductTime	扣款时间	N
     * exTxnSeq	还款交易流水号	N
     * deductTransNo	还款交易顺序号	N
     * setupDate	扣款渠道	N
     * channelPayId	第三方支付通道商户	Y
     * deductTransSeq	第三方支付扣款交易流水号	Y
     * cardNo	扣款卡号	Y
     * repayType	还款资金结算方式	N
     * orderType	还款方式	N
     * compenAcctType	还款账户类型	N
     * schdPrin	应还本金	N
     * schdInt	应还利息	N
     * schdPen	应还罚息	N
     * transAmount	交易金额	N
     * paidPrin	本金发生额	N
     * paidInt	利息发生额	N
     * paidPen	罚息发生额	N
     *
     * @param bank                 资方名称
     * @param stageOrderWithSuffix
     * @return
     */
    @Override
    public String analysis(String bank, String stageOrderWithSuffix) {
        log.info("{}还款详情解析原始数据：{}", bank, stageOrderWithSuffix);
        // 拆解解析结果 CH202102181056389|9#1-1#9
        List<String> stageOrderNos = Splitter.on(SPLIT_SYMBOL_1).splitToList(stageOrderWithSuffix);
        // 订单|期号 CH202102181056389|9
        String stageOrderWithStages = stageOrderNos.get(0);
        // 资方需求期次信息 1-1
        String seqNo = stageOrderNos.get(1);
        // 最后一期还款计划 9
        Integer lastStageNo = Integer.valueOf(stageOrderNos.get(2));
        List<String> orderNoAndStage = Splitter.on(SPLIT_SYMBOL_2).splitToList(stageOrderWithStages);
        // 订单号
        String orderNo = orderNoAndStage.get(0);
        // 还款计划期号
        List<Integer> stageNos = orderNoAndStage.stream().filter(str -> !orderNo.equals(str)).map(Integer::valueOf).collect(toList());

        // 订单详情
        StageOrder order = stageOrderService.getStageOrderByOrderAndFund(orderNo, bank);
        // 还款计划列表
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByOrderNoAndStageNo(orderNo, stageNos, bank);
        // 最后一期的分期计划
        Optional<StagePlan> stagePlanOptional = stagePlans.stream().filter(stagePlan -> lastStageNo.equals(stagePlan.getStageNo())).findFirst();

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
        // 获取扣款金额
        boolean isAdvanceSettle = stagePlanService.settleAdvanceAfterRepayByHb(stagePlans);
        Integer repaidAmount = stagePlanService.getAmount(stagePlans,
                transLog.getSubTransType().equals(bank + "_" + TranType.OFFLINE_REPAY.toString()), isAdvanceSettle);
        String principal = getPrincipal(stagePlans);
        String interest = getInterest(stagePlans, repaidAmount);
        String damageFee = getDamage(stagePlans);
        String tradeDt = null;
        if (isAdvanceSettle
                || stagePlans.get(0).getRepayDate().before(lastStagePlan.getHbRepaidTime())) {
            tradeDt = DateUtils.dateToString(lastStagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD);
        } else {
            tradeDt = DateUtils.dateToString(stagePlans.get(0).getRepayDate(), DateStyle.YYYYMMDD);
        }
        StringBuilder builder = new StringBuilder();
        builder.append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append(BANK_SPLIT_SYMBOL)
                .append(order.getLoanReceiptNo()).append(BANK_SPLIT_SYMBOL)
                // 交易日期
                .append(tradeDt).append(BANK_SPLIT_SYMBOL)
                // 交易时间
                .append(DateUtils.dateToString(lastStagePlan.getHbRepaidTime(), DateStyle.HHMMSS)).append(BANK_SPLIT_SYMBOL)
                // 扣款日期
                .append(tradeDt).append(BANK_SPLIT_SYMBOL)
                // 扣款时间
                .append(DateUtils.dateToString(lastStagePlan.getHbRepaidTime(), DateStyle.HHMMSS)).append(BANK_SPLIT_SYMBOL)
                .append(transLog.getBizSerial()).append(BANK_SPLIT_SYMBOL)
                .append(seqNo).append(BANK_SPLIT_SYMBOL)
                .append(getSetupDate(transLog)).append(BANK_SPLIT_SYMBOL)
                .append(getChannelPayId(transLog.getDeductChannel())).append(BANK_SPLIT_SYMBOL)
                .append(Strings.isNullOrEmpty(transLog.getSerialNo()) ? "" : transLog.getSerialNo()).append(BANK_SPLIT_SYMBOL)
                .append(getCardNo(transLog,order)).append(BANK_SPLIT_SYMBOL)
                .append(getRepayType(transLog)).append(BANK_SPLIT_SYMBOL)
                .append(getOrderType(stagePlans)).append(BANK_SPLIT_SYMBOL)
                .append("I").append(BANK_SPLIT_SYMBOL)
                .append(principal).append(BANK_SPLIT_SYMBOL)
                .append(interest).append(BANK_SPLIT_SYMBOL)
                .append(damageFee).append(BANK_SPLIT_SYMBOL)
                .append(MoneyUtil.fen2Yuan(repaidAmount)).append(BANK_SPLIT_SYMBOL)
                .append(principal).append(BANK_SPLIT_SYMBOL)
                .append(interest).append(BANK_SPLIT_SYMBOL)
                .append(damageFee);
        return builder.toString();
    }

    /**
     * 扣款渠道
     *
     * @param transLog
     * @return
     */
    private String getSetupDate(TransLog transLog) {
        return !(DbKeyThreadlocalStore.getBankThreadLocal() + "_" + TranType.OFFLINE_REPAY.name()).equals(transLog.getSubTransType()) ? "A" : "B";
    }

    /**
     * 还款资金结算方式
     *
     * @param transLog
     * @return
     */
    private String getRepayType(TransLog transLog) {
        return !(DbKeyThreadlocalStore.getBankThreadLocal() + "_" + TranType.OFFLINE_REPAY.name()).equals(transLog.getSubTransType()) ? "01" : "02";
    }

    /**
     * BT202006181000062
     * 计算罚息
     *
     * @param stagePlans
     * @return
     */
    private String getDamage(List<StagePlan> stagePlans) {
        return stagePlanService.isOverdueAfterRepay(stagePlans.get(0)) ?
                MoneyUtil.fen2Yuan(stagePlans.stream().map(stagePlan ->
                        stagePlan.getDamageFee() != null ? stagePlan.getDamageFee() : 0
                ).reduce(Math::addExact).orElse(0)).toString()
                : "0";
    }

    /**
     * 计算利息
     *
     * @param stagePlans
     * @param amount
     * @return
     */
    private String getInterest(List<StagePlan> stagePlans, Integer amount) {
        return stagePlanService.settleAdvanceAfterRepayByHb(stagePlans) ?
                // 提前结清按照还款金额计算
                MoneyUtil.fen2Yuan(Math.subtractExact(amount,
                        stagePlans.stream()
                                .map(StagePlan::getPrincipal)
                                .reduce(Math::addExact)
                                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "金额异常")))).toString() :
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
    private String getPrincipal(List<StagePlan> stagePlans) {
        return MoneyUtil.fen2Yuan(stagePlans.stream()
                .map(StagePlan::getPrincipal)
                .reduce(Math::addExact)
                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "金额异常"))
        ).toString();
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
     * 第三方支付通道商户
     *
     * @param origin
     * @return
     */
    private String getChannelPayId(String origin) {
        String channelPayId;
        switch (origin) {
            case "BAOFOOPAY":
                channelPayId = "01";
                break;
            case "ALLINPAY":
                channelPayId = "02";
                break;
            default:
                channelPayId = "";
                break;
        }
        return channelPayId;
    }

    private String getCardNo(TransLog transLog, StageOrder order) {
        return StringUtils.isEmpty(transLog.getCardNo()) ? order.getLendCardNo() : transLog.getCardNo();
    }



}
