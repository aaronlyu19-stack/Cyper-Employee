package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.yillion;

import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * 亿联银行还款对账
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 7:02 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionRepayAnalysisService implements IAnalysisService {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderMapper stageOrderMapper;

    /**
     * 解析还款计划文件
     * 0	ACCOUNT_DATE	账务日期
     * 1	TRADE_DATE	交易日期
     * 2	TRADE_TIME	交易时间
     * 3	TRADE_NO	交易序号
     * 4	CHANNEL_TRADE_NO	还款交易流水号
     * 5	FUND_TRACE_NO	资金划转交易流水号
     * 6	LOAN_NO	借据号
     * 7	TRACE_CARD_NO	交易卡号
     * 8	TRACE_TYPE	交易类型
     * 9	REPAY_ACCOUNT_TYPE	还款账户类型
     * 10	FUND_AMOUNT	交易金额
     * 11	PRINCE_OCCUR_AMOUNT	本金发生额
     * 12	INTEREST_OCCUR_AMOUNT	利息发生额
     * 13	DESERVED_INTEREST_AMOUNT	罚息发生额
     * 20220310|20220309|181102|2-1|OFFLINE_REPAY_RESERVE_20220309_1013||YILHUANB20210514020500339051||
     * REPAY_DEPOSIT|I|43.61|42.29|1.02|0.3
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> lists = Lists.newArrayList();
            String str;
            List<String> strs;
            String transSerial;
            while (scanner.hasNextLine()) {
                // 读取每条数据
                str = scanner.nextLine();
                // 拆分字符串
                strs = Splitter.on("|").splitToList(str);
                transSerial = strs.get(4);
                TransLog transLog = getTransLog(transSerial);
                if (transLog == TransLogService.EMPTY) {
                    log.warn("未找到关联信息，资方数据：{}", str);
                    continue;
                }
                String stageOrderNo = transLog.getStageOrderNo();
                List<Integer> stageNos = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                        .boxed().collect(toList());
                // 仅查到单期还款计划（则正常到期扣款or线下还款）
                if (stageNos.size() == 1) {
                    // 提前结清
                    if ("ADV_SETTLE".equalsIgnoreCase(strs.get(8))) {
                        handleAdvanceSettle(str, type, lists, strs, stageOrderNo,transLog.getBank());
                    } else {
                        BigDecimal actualAmount = yuan2fen(strs.get(10));
                        BigDecimal princialAmount = yuan2fen(strs.get(11));
                        BigDecimal interestAmt = yuan2fen(strs.get(12));
                        BigDecimal penaltyAmt = yuan2fen(strs.get(13));

                        StageOrder stageOrder = getStageOrder(stageOrderNo,transLog.getBank());

                        // 正常到期扣款Or线下逾期还款
                        RepayReconInfo param = RepayReconInfo.builder()
                                .transId(stageOrder.getLoanReceiptNo())
                                .reconType(type)
                                .stage(String.valueOf(stageNos.get(0)))
                                .transDate(strs.get(1))
                                .totalAmount(actualAmount)
                                .actualRepaidPrincipal(princialAmount.intValue())
                                .actualRepaidInterest(interestAmt.intValue())
                                .actualRepaidPenalty(penaltyAmt.intValue())
                                .transStatus(TransResultStatus.SUCCESS)
                                .originData(str)
                                .build();
                        lists.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
                    }
                } else {
                    handleOnlineAdvanceSettle(str, type, lists, strs, transLog, stageOrderNo, stageNos);
                }
            }
            return lists;
        }
    }

    private void handleOnlineAdvanceSettle(String curLine, String type, List<JSONObject> lists, List<String> strs, TransLog transLog, String stageOrderNo, List<Integer> stageNos) {
        StageOrder stageOrder = getStageOrder(stageOrderNo,transLog.getBank());
        BigDecimal actualAmount = yuan2fen(strs.get(10));
        BigDecimal interestAmt = yuan2fen(strs.get(12));
        BigDecimal penaltyAmt = yuan2fen(strs.get(13));
        // 线上提前结清
        List<StagePlan> stagePlans = getStagePlans(stageOrder.getStageOrderNo(), stageNos,transLog.getBank());
        Integer principalTotal = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Math::addExact).orElse(0);
        Map<Integer, StagePlan> stageMap = stagePlans.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
        List<JSONObject> tmpLists = stageNos.stream()
                .map(stageNo -> {
                    // 是否是缩期那一期
                    boolean shrinkStage = stageNo.equals(transLog.getBeginStage());
                    StagePlan stagePlan = stageMap.get(stageNo);

                    BigDecimal totalAmount = shrinkStage  ?
                            actualAmount.subtract(new BigDecimal(principalTotal))
                                    .add(new BigDecimal(stagePlan.getPrincipal()))
                            : new BigDecimal(stagePlan.getPrincipal());

                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(stageOrder.getLoanReceiptNo())
                            .reconType(type)
                            .stage(String.valueOf(stageNo))
                            .transDate(strs.get(1))
                            .totalAmount(totalAmount)
                            .actualRepaidPrincipal(stagePlan.getPrincipal())
                            .actualRepaidInterest(shrinkStage ? interestAmt.intValue() : 0)
                            .actualRepaidPenalty(shrinkStage ? penaltyAmt.intValue() : 0)
                            .transStatus(TransResultStatus.SUCCESS)
                            .originData(curLine)
                            .build();

                    return JSONObject.parseObject(JSONObject.toJSONString(param));
                })
                .collect(toList());
        if (tmpLists.size() > 0) {
            lists.addAll(tmpLists);
        }
    }

    private void handleAdvanceSettle(String curLine, String type, List<JSONObject> lists, List<String> strs, String stageOrderNo,String bank) {
        BigDecimal actualAmount = yuan2fen(strs.get(10));
        BigDecimal interestAmt = yuan2fen(strs.get(12));
        BigDecimal penaltyAmt = yuan2fen(strs.get(13));

        StageOrder stageOrder = getStageOrder(stageOrderNo,bank);
        List<StagePlan> stagePlans = getStagePlans(stageOrderNo, Collections.emptyList(),bank);
        Map<Integer, StagePlan> stagePlanMap = stagePlans.stream().collect(toMap(StagePlan::getStageNo, stagePlan -> stagePlan));
        Integer maxStageNo = stageOrder.getTotalStage();
        boolean unComplete = true;
        for (int i = maxStageNo; i >= 0 && unComplete; i--) {
            StagePlan stagePlan = stagePlanMap.get(i);
            StagePlan earlyStagePlan = stagePlanMap.get(i - 1);
            // 剩余金额可以满足两期的本金
            BigDecimal curAmount = new BigDecimal(stagePlan.getPrincipal());
            if (earlyStagePlan != null
                    && new BigDecimal(stagePlan.getPrincipal() + earlyStagePlan.getPrincipal()).compareTo(actualAmount) <= 0) {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(stageOrder.getLoanReceiptNo())
                        .reconType(type)
                        .stage(String.valueOf(i))
                        .transDate(strs.get(1))
                        .totalAmount(curAmount)
                        .transStatus(TransResultStatus.SUCCESS)
                        .actualRepaidPrincipal(curAmount.intValue())
                        .originData(curLine)
                        .build();
                actualAmount = actualAmount.subtract(curAmount);
                lists.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            } else {
                unComplete = false;
                // 剩余金额不足两期本金
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(stageOrder.getLoanReceiptNo())
                        .reconType(type)
                        .stage(String.valueOf(i))
                        .transDate(strs.get(1))
                        .totalAmount(actualAmount)
                        .transStatus(TransResultStatus.SUCCESS)
                        .actualRepaidPrincipal(curAmount.intValue())
                        .actualRepaidInterest(interestAmt.intValue())
                        .actualRepaidPenalty(penaltyAmt.intValue())
                        .originData(curLine)
                        .build();
                lists.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        }
    }

    private BigDecimal yuan2fen(String amt) {
        return MoneyUtil.yuan2FenDecimal(amt);
    }

    private StageOrder getStageOrder(String stageOrderNo,String bank){
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(bank);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(stageOrders)){
            return stageOrders.get(0);
        }
       return StageOrderService.EMPTY;
    }

    private TransLog getTransLog(String transSerial){
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(transSerial);
        List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)){
            return transLogs.get(0);
        }
        return TransLogService.EMPTY;
    }

    public List<StagePlan> getStagePlans(String stageOrderNo, List<Integer> stageNoList,String bank) {
        if (StringUtils.isEmpty(stageOrderNo)) {
            return Lists.newArrayList();
        }
        StageOrder stageOrder = getStageOrder(stageOrderNo,bank);
        StagePlanExample stagePlanExample = new StagePlanExample();
        StagePlanExample.Criteria criteria = stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andFundEqualTo(bank);

        if (CollectionUtils.isNotEmpty(stageNoList)){
            criteria.andStageNoIn(stageNoList);
        }
        stagePlanExample.setOrderByClause("stage_no");
        List<StagePlan> stagePlanList = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stageNoList)) {
            return Lists.newArrayList();
        }
        stagePlanList.forEach(stagePlan -> stagePlan.setLoanReceiptNo(stageOrder.getLoanReceiptNo()));

        return stagePlanList;
    }
}
