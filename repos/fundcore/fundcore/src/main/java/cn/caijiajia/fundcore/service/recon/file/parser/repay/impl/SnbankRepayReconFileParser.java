package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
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
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * 苏宁银行还款对账解析
 *
 * @author liuchenglong
 * @date 2022/03/31/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SNBANK)
public class SnbankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {


    private static final String SPLIT = "|";
    private static final String SUCCESS = "1";


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        // 1 银行还款流水号;     2 苏宁银行借据号;     3 客户身份证号;       4 还款日期;
        // 5 还款时间;          6 还款种类           7 实还本金（单位：元）;8 实还利息（单位：元）;
        // 9 实还罚息（单位：元）10 实还融担费（单位：元）11 处理状态 ;       12 还款结果说明
        List<String> args = com.google.common.collect.Lists.newArrayList(Splitter.on(SPLIT).split(curLine));
        List<JSONObject> lists = Lists.newArrayList();
        // 处理状态（1-成功 2-失败）
        String repayStatus = args.get(10);
        // 还款种类：(1-全部归还 2-归还欠款/逾期还款 4-代偿 5-线下还款 6-代偿后还款)
        List<String> repayTypeList = Lists.newArrayList("1", "2", "5");
        String repayType = args.get(5);
        if (!Objects.equals(SUCCESS, repayStatus) || !repayTypeList.contains(repayType)) {
            return lists;
        }
        // 借据号
        String transId = args.get(1);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
        if (Objects.isNull(stageOrder)) {
            return lists;
        }
        // 还款申请流水号
        String serialNo = args.get(0);
        TransLog transLog = transLogService.selectTransLogBySerialNo(serialNo);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(stageOrder.getStageOrderNo(), transLog.getBeginStage());
        BigDecimal principle = yuan2Fen(args.get(6));
        BigDecimal interest = yuan2Fen(args.get(7));
        BigDecimal penalty = yuan2Fen(args.get(8));
        // 还款总额
        BigDecimal totalAmount = principle.add(interest).add(penalty);
        // 是否结清
        boolean isSettle = Objects.equals(transLog.getEndStage(), stagePlan.getTotalStage());

        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(transId)
                .transDate(DateUtils.stringToString(args.get(3), DateStyle.YYYYMMDD))
                .totalAmount(totalAmount)
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .stage(String.valueOf(transLog.getBeginStage()))
                .reconType(context.getReconType())
                //实还本金
                .actualRepaidPrincipal(principle.intValue())
                //实还利息
                .actualRepaidInterest(interest.intValue())
                //实还罚息
                .actualRepaidPenalty(penalty.intValue())
                .build();

        if (isSettle) {
            lists.addAll(splitRepayReconInfo(repayReconInfo, stageOrder));
        } else {
            lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
        }
        return lists;
    }

    protected List<JSONObject> splitRepayReconInfo(RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        String stageOrderNo = stageOrder.getStageOrderNo();
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        Integer beginStage = Integer.valueOf(repayReconInfo.getStage());
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(beginStage,
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        // 除首期的所有本金和
        int remainTotalPrincipal = stagePlans.stream().filter(v -> !Objects.equals(beginStage, v.getStageNo())).mapToInt(StagePlan::getPrincipal).sum();
        // 首期还款总额 = 总额 - 除首期的所有本金和
        BigDecimal beginTotalAmount = repayReconInfo.getTotalAmount().subtract(new BigDecimal(remainTotalPrincipal));
        for (StagePlan stagePlan : stagePlans) {
            // 每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            RepayReconInfo reconInfo = RepayReconInfo.builder()
                    .transId(repayReconInfo.getTransId())
                    .reconType(repayReconInfo.getReconType())
                    .transDate(repayReconInfo.getTransDate())
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(repayReconInfo.getOriginData())
                    .stage(String.valueOf(stagePlan.getStageNo()))
                    .actualRepaidPrincipal(principle.intValue())
                    .actualRepaidPenalty(0)
                    .build();

            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!Objects.equals(stagePlan.getStageNo(), beginStage)) {
                reconInfo.setTotalAmount(principle);
                reconInfo.setActualRepaidInterest(0);
            } else {
                reconInfo.setTotalAmount(beginTotalAmount);
                reconInfo.setActualRepaidInterest(beginTotalAmount.subtract(principle).intValue());
            }
            repayReconInfos.add(reconInfo);
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

    private BigDecimal yuan2Fen(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(yuan).movePointRight(2);
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> format = com.google.common.collect.Lists.newArrayList(Splitter.on("|").split(curLine));
        if (format.size() == 2){
            return true;
        }
        return false;
    }

}
