package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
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

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XYXJ)
public class XyxjRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    private static final String split = "^?";

    private static final String LOAN_RECOVERY_MODEL = "05";

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("兴业消金还款对账内容, cur_line:{}", curLine);
        List<String> args = Lists.newArrayList(Splitter.on(split).split(curLine));
        List<JSONObject> lists = Lists.newArrayList();

        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(args.get(5))
                .stage(args.get(11))
                .transDate(DateUtils.stringToString(args.get(4), DateStyle.YYYY_MM_DD))
                .totalAmount((new BigDecimal(args.get(7)).multiply(new BigDecimal(100))))
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .reconType(context.getReconType())
                .actualRepaidPrincipal((new BigDecimal(args.get(12)).multiply(new BigDecimal(100))).intValue()) //实还本金
                .actualRepaidInterest((new BigDecimal(args.get(13)).multiply(new BigDecimal(100))).intValue()) //实还利息
                .actualRepaidPenalty((new BigDecimal(args.get(15)).multiply(new BigDecimal(100))).intValue()) //实还罚息
                .build();

        String recoveryModel = args.get(23);
        // 提前结清，存在缩期，需要拆分
        if (StringUtils.equals("FS", args.get(20))) {
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(args.get(5));
            lists.addAll(splitRepayReconInfo(repayReconInfo, stageOrder, recoveryModel));
        } else if (!LOAN_RECOVERY_MODEL.equals(recoveryModel)){
            lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
        }
        return lists;

    }

    private List<JSONObject> splitRepayReconInfo(RepayReconInfo repayReconInfo, StageOrder stageOrder, String fundMode) {
        String stageOrderNo = stageOrder.getStageOrderNo();
        List<RepayReconInfo> repayReconInfos = com.aliyun.openservices.shade.com.google.common.collect.Lists.newArrayList();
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
            // 如果是提前结清 且回收模式为05 （走代偿，则），实标为回购
            if (LOAN_RECOVERY_MODEL.equals(fundMode)) {
                reconInfo.setActualLabel(ClearingRepayLabelEnum.BUYBACK.getCode());

                StagePlan updatePlan = new StagePlan();
                updatePlan.setId(stagePlan.getId());
                updatePlan.setIsMargin(true);
                updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
                stagePlanService.updateByPrimaryKeySelective(updatePlan);
            }
            repayReconInfos.add(reconInfo);
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

}
