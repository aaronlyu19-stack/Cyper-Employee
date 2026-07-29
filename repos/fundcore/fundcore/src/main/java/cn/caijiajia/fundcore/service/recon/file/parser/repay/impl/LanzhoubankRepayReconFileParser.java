package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.LANZHOUBANK)
public class LanzhoubankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {
    private static final String split = "\\|";

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("兰州银行还款对账内容:{}", curLine);
//      List<String> args = Lists.newArrayList(Splitter.on(split).split(curLine));
        List<String> args = Arrays.asList(curLine.split("\\|"));
        List<JSONObject> lists = Lists.newArrayList();
        String transDate = "";
        log.info("兰州银行还款对账内容size:{}", args.size());
        if (StringUtils.isNotEmpty(args.get(17))) {
            transDate = DateUtils.stringToString(args.get(17), DateStyle.YYYY_MM_DD);
        } else {
            transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
        }
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(args.get(2))
                .stage(args.get(3))
                .transDate(transDate)
                .totalAmount((new BigDecimal(args.get(5)).multiply(new BigDecimal(100))))
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .reconType(context.getReconType())
                .actualRepaidPrincipal((new BigDecimal(args.get(6)).multiply(new BigDecimal(100))).intValue()) //实还本金
                .actualRepaidInterest((new BigDecimal(args.get(7)).multiply(new BigDecimal(100))).intValue()) //实还利息
                .actualRepaidPenalty((new BigDecimal(0).multiply(new BigDecimal(100))).intValue()) //实还罚息
                .build();

        // 提前结清，存在缩期，需要拆分
        if (StringUtils.equals("1", args.get(19))) {
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(args.get(2));
            lists.addAll(splitRepayReconInfo(stageOrder.getStageOrderNo(), repayReconInfo));
        } else {
            lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
        }
        return lists;

    }

    @Override
    protected List<JSONObject> splitRepayReconInfo(String stageOrderNo, RepayReconInfo repayReconInfo) {
        log.info("兰州银行缩期处理repayReconInfo:{}", JSON.toJSONString(repayReconInfo));
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        log.info("兰州银行缩期处理stagePlans:{}", JSON.toJSONString(stagePlans));
        for (StagePlan stagePlan : stagePlans) {
            // 根据还款计划盲拆提前结清订单
            BigDecimal leftAmount = repayReconInfo.getTotalAmount();
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            // 当剩余金额大于当期本金时，可以继续处理
            if (leftAmount.compareTo(principle) >= 0) {
                RepayReconInfo reconInfo = RepayReconInfo.builder().
                        transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
                // 统计剩余还款金额
                repayReconInfo.setTotalAmount(leftAmount.subtract(principle));
            } else {
                RepayReconInfo lastRepayReconInfo = repayReconInfos.get(repayReconInfos.size() - 1);
                lastRepayReconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
                lastRepayReconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());
                lastRepayReconInfo.setTotalAmount(lastRepayReconInfo.getTotalAmount().add(repayReconInfo.getTotalAmount()));
                break;
            }
        }
        for (RepayReconInfo r:repayReconInfos){
            if (Integer.parseInt(r.getStage()) == (Integer.parseInt(repayReconInfo.getStage()) + 1)){
                r.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
            }
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }


}
