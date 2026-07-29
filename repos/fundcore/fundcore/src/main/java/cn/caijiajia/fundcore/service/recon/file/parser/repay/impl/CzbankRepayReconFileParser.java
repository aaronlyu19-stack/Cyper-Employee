package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.CzbankFileUtil;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * 稠州还款对账解析
 *
 * @author liuchenglong
 * @date 2022/01/17/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CZBANK)
public class CzbankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {


    private static final String SUCCESS = "S";


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        // 对账文件每行纪录，各个字段所占长度
        // 1.记账日期  2.银行交易柜员号	 3.银行流水号	 4.支付流水号	 5.外部流水号	6.还款时间  7.还款币种	 8.还款金额	9.还款手续费
        // 10.还款类型  11.还款状态  12.已退款金额   13.交易备注  14.订单返回码	15.扣款系统时间  16.合同编号  17.保留字段1  18.借据号
        List<Integer> lengths = Lists.newArrayList(8, 32, 36, 36, 36, 14, 3, 12, 12, 2, 1, 12, 64, 10, 14, 32, 200, 32);
        List<String> args = CzbankFileUtil.substring(lengths, curLine);
        List<JSONObject> lists = Lists.newArrayList();
        // S-成功 F-失败  E-支付失败 P-处理中
        String repayStatus = args.get(10);
        if (!Objects.equals(SUCCESS, repayStatus)) {
            return lists;
        }
        // 借据号
        String transId = args.get(17);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
        if (Objects.isNull(stageOrder)) {
            log.info("稠州银行还款对账解析，订单不存在，解析ags:{}", JSON.toJSONString(args));
            return lists;
        }
        // 还款申请流水号
        String serialNo = args.get(4);
        TransLog transLog = transLogService.selectTransLogBySerialNo(serialNo);
        if (Objects.isNull(transLog)) {
            log.info("稠州银行还款对账解析，tran_log不存在，解析ags:{}", JSON.toJSONString(args));
            return lists;
        }
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(stageOrder.getStageOrderNo(), transLog.getBeginStage());
        // 还款总额 = 还款金额 - 担保费
        BigDecimal totalAmount = (new BigDecimal(args.get(7))).subtract(new BigDecimal(args.get(8)));
        // 是否结清
        boolean isSettle = Objects.equals(transLog.getEndStage(), stagePlan.getTotalStage());

        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(transId)
                .transDate(DateUtils.stringToString(args.get(0), DateStyle.YYYYMMDD))
                .totalAmount(totalAmount)
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .stage(String.valueOf(transLog.getBeginStage()))
                .reconType(context.getReconType())
                //实还本金
                .actualRepaidPrincipal(stagePlan.getPrincipal())
                //实还利息
                .actualRepaidInterest(totalAmount.intValue() - stagePlan.getPrincipal())
                //实还罚息
                .actualRepaidPenalty(0)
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

}
