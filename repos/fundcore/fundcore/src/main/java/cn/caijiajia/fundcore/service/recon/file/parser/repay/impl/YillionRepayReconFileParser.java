package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.*;

/**
 * 亿联银行还款结果对账
 *
 * @Author wangjingyuan
 * @Date 2020/9/18 4:35 下午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.YILLION)
public class YillionRepayReconFileParser extends AbstractClearingRepayReconHandler {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 格式化亿联还款对账字符串
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> lists = new ArrayList<>();
        // 拆分字符串
        List<String> strs = Splitter.on("|").splitToList(curLine);
        String transSerial = strs.get(4);
        TransLog transLog = transLogService.findTransLogNoBlobByBizSerial(transSerial);
        if (transLog == TransLogService.EMPTY) {
            log.warn("未找到关联信息，资方数据：{}", curLine);
            return null;
        }
        String stageOrderNo = transLog.getStageOrderNo();
        List<Integer> stageNos = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                .boxed().collect(toList());
        // 仅查到单期还款计划（则正常到期扣款or线下还款）
        if (stageNos.size() == 1) {
            // 提前结清
            if ("ADV_SETTLE".equalsIgnoreCase(strs.get(8))) {
                handleAdvanceSettle(curLine, context.getReconType(), lists, strs, stageOrderNo);
            } else {
                BigDecimal actualAmount = new BigDecimal(strs.get(10)).multiply(new BigDecimal(100));
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                // 正常到期扣款Or线下逾期还款
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(stageOrder.getLoanReceiptNo())
                        .reconType(context.getReconType())
                        .stage(String.valueOf(stageNos.get(0)))
                        .transDate(strs.get(1))
                        .totalAmount(actualAmount)
                        .actualRepaidPrincipal(MoneyUtil.yuan2Fen(strs.get(11)))
                        .actualRepaidInterest(MoneyUtil.yuan2Fen(strs.get(12)))
                        .actualRepaidPenalty(MoneyUtil.yuan2Fen(strs.get(13)))
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        .build();

                lists.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } else {
            handleOnlineAdvanceSettle(curLine, context.getReconType(), lists, strs, transLog, stageOrderNo, stageNos);
        }
        return lists;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }

    /**
     * 处理线上结清
     *
     * @param curLine
     * @param type
     * @param lists
     * @param strs
     * @param transLog
     * @param stageOrderNo
     * @param stageNos
     */
    private void handleOnlineAdvanceSettle(String curLine, String type, List<JSONObject> lists, List<String> strs, TransLog transLog, String stageOrderNo, List<Integer> stageNos) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        BigDecimal actualAmount = new BigDecimal(strs.get(10)).multiply(new BigDecimal(100));
        // 线上提前结清
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrder.getStageOrderNo(), stageNos);
        Integer principalTotal = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Math::addExact).orElse(0);
        Map<Integer, List<StagePlan>> stageMap = stagePlans.stream().collect(groupingBy(StagePlan::getStageNo));
        List<JSONObject> tmpLists = stageNos.stream()
                .map(stageNo -> {
                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(stageOrder.getLoanReceiptNo())
                            .reconType(type)
                            .stage(String.valueOf(stageNo))
                            .transDate(strs.get(1))
                            .totalAmount(stageNo.equals(transLog.getBeginStage()) ?
                                    actualAmount.subtract(new BigDecimal(principalTotal))
                                            .add(new BigDecimal(stageMap.get(stageNo).get(0).getPrincipal()))
                                    : new BigDecimal(stageMap.get(stageNo).get(0).getPrincipal()))
                            .actualRepaidPrincipal(stageMap.get(stageNo).get(0).getPrincipal())
                            .actualRepaidInterest(stageNo.equals(transLog.getBeginStage()) ? MoneyUtil.yuan2Fen(strs.get(12)) : 0)
                            .actualRepaidPenalty(stageNo.equals(transLog.getBeginStage()) ? MoneyUtil.yuan2Fen(strs.get(13)) : 0)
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

    /**
     * 处理提前结清
     *
     * @param curLine
     * @param type
     * @param lists
     * @param strs
     * @param stageOrderNo
     */
    private void handleAdvanceSettle(String curLine, String type, List<JSONObject> lists, List<String> strs, String stageOrderNo) {
        BigDecimal actualAmount = new BigDecimal(strs.get(10)).multiply(new BigDecimal(100));
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        Map<Integer, StagePlan> stagePlanMap = stagePlans.stream().collect(toMap(StagePlan::getStageNo, stagePlan -> stagePlan));
        Integer maxStageNo = stageOrder.getTotalStage();
        boolean unComplete = true;
        for (int i = maxStageNo; i >= 0 && unComplete; i--) {
            StagePlan stagePlan = stagePlanMap.get(i);
            StagePlan earlyStagePlan = stagePlanMap.get(i - 1);
            // 剩余金额可以满足两期的本金
            if (earlyStagePlan != null
                    && new BigDecimal(stagePlan.getPrincipal() + earlyStagePlan.getPrincipal()).compareTo(actualAmount) <= 0) {
                BigDecimal curAmount = new BigDecimal(stagePlan.getPrincipal());
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(stageOrder.getLoanReceiptNo())
                        .reconType(type)
                        .stage(String.valueOf(i))
                        .transDate(strs.get(1))
                        .totalAmount(curAmount)
                        .actualRepaidPrincipal(stagePlan.getPrincipal())
                        .transStatus(TransResultStatus.SUCCESS)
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
                        .actualRepaidPrincipal(stagePlan.getPrincipal())
                        .actualRepaidInterest(MoneyUtil.yuan2Fen(strs.get(12)))
                        .actualRepaidPenalty(MoneyUtil.yuan2Fen(strs.get(13)))
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        .build();
                lists.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        }
    }
}
