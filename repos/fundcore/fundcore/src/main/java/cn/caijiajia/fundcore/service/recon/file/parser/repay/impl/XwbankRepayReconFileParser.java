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
import org.mvel2.util.Make;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


/**
 * 新网银行还款对账解析
 *
 * @author liuchenglong
 * @date 2022/06/29/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XWBANK)
public class XwbankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {


    private static final String SPLIT = "|";
    private static final String SUCCESS = "S";
    private static final String EARLY_SETTLE = "提前结清";
    private static final List<String> REPAY_MODE_LIST = Lists.newArrayList("到期还款", "提前结清", "逾期还款");


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        // 0对账日期；1交易发起时间；2产品编码；3合作伙伴订单编号；4新网借据编号；5商户编号；6放款时间；7合同到期时间；8用户姓名；
        // 9用户身份证号；10客群标识；11执行利率；12分期期数；13还款对应期数；14还款后剩余本金；15还款总额；16还款本金；17还款利息；
        // 18还款费用；19逾期天数；20逾期罚息；21逾期滞纳金；22还款平台费用；23还款平台罚费；24还款提前还款手续费；25还款提前结清手续费；
        // 26应分总额；27应分利息；28应分罚息；29应分滞纳金；30应分费用；31应分提前还款手续费；32应分提前结清手续费；33还款类型；
        // 34子交易类型；35还款交易流水号；36借据状态；37备注；38还款状态；39外部支付流水号；40周期账单ID；41本次还款已贴息金额；
        // 42已收贴息金额总和；43结清时应退贴息金额；
        List<String> args = com.google.common.collect.Lists.newArrayList(Splitter.on(SPLIT).split(curLine));
        List<JSONObject> lists = Lists.newArrayList();
        // 处理状态（S-成功）
        String repayStatus = args.get(38);
        // 33还款类型
        String repayMode = args.get(33);
        // 只处理成功的，且还款类型是("到期还款", "提前结清", "逾期还款")，
        // 且子交易类型为("代扣", "代还")--暂时不做该判断
        if (!Objects.equals(SUCCESS, repayStatus)
                || !REPAY_MODE_LIST.contains(repayMode)) {
            return lists;
        }
        // 新网没有借据号，取订单号
        String transId = args.get(3);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
        if (Objects.isNull(stageOrder)) {
            log.warn("新网银行还款对账，所给订单数据不存在，订单号（借据号）:{}，3原始数据:{}", transId, JSON.toJSONString(args));
            return lists;
        }
        String stageOrderNo = stageOrder.getStageOrderNo();
        // 批扣流水号
        String batchDeductSerialNo = args.get(35);
        // 39外部支付流水号--数禾发起还款的流水号;  35还款交易流水号 -- 资方批扣回调时，对账使用该流水号
        String serialNo = StringUtils.isBlank(args.get(39)) ? batchDeductSerialNo : args.get(39);
        TransLog transLog = transLogService.selectTransLogBySerialNoAndStageOrderNo(serialNo, stageOrderNo);
        if (Objects.isNull(transLog)) {
            if (StringUtils.isNotBlank(batchDeductSerialNo)) {
                // 为了修复批扣重复流水号的问题，拼接流水号，避免同一个用户多笔订单同时批扣流水号重复；规则：32位流水号 + "_" + 订单号
                serialNo = batchDeductSerialNo + "_" + stageOrderNo;
                transLog = transLogService.selectTransLogBySerialNoAndStageOrderNo(serialNo, stageOrderNo);
            }
            if (Objects.isNull(transLog)) {
                log.warn("新网银行还款对账，所给还款交易流水号对应trans_log数据不存在，35还款交易流水号:{}，原始数据:{}", serialNo, JSON.toJSONString(args));
                return lists;
            }
        }
        BigDecimal principle = yuan2Fen(args.get(16));
        BigDecimal interest = yuan2Fen(args.get(17));
        // 15还款总额
        BigDecimal totalAmount = yuan2Fen(args.get(15));
        // 实结罚息--20逾期罚息 + 23还款平台罚费
        BigDecimal penalty = yuan2Fen(args.get(20)).add(yuan2Fen(args.get(23)));
        // 担保费-- 22还款平台费用
        BigDecimal warrantyFee = yuan2Fen(args.get(22));
        // 提前结清手续费--25还款提前结清手续费
        BigDecimal earlySettleFee = yuan2Fen(args.get(25));
        // 实结手续费--新网剩余费用存入
        BigDecimal repaidFee = totalAmount.subtract(principle).subtract(interest)
                .subtract(penalty).subtract(warrantyFee).subtract(earlySettleFee);
        int repaidFeeInt = Math.max(0, repaidFee.intValue());

        // 1交易发起时间:该笔还款对应的交易发起日期，如出现跨日回盘，如1号发起，3号回盘，该日期体现为1号，例：yyyy-MM-dd HH:MM:SS
        String transDate = DateUtils.stringToString(args.get(1), DateStyle.YYYYMMDD);

        // 13还款对应期数:该笔还款对应还款计划的第几期，提前结清时为最后一期
        String stageNo = args.get(13);

        if (Objects.equals(EARLY_SETTLE, repayMode)) {
            List<Integer> stageNoList = new ArrayList<>();
            for (int i = transLog.getBeginStage(); i <= transLog.getEndStage(); i++) {
                stageNoList.add(i);
            }
            List<StagePlan> stagePlanList = stagePlanService.getStagePlans(transId, stageNoList);
            // 除提前结清首期外，剩余期数本金和
            int exceptFirstPrincipalTotal = getPrincipleTotalAfterStage(stagePlanList);
            stagePlanList.sort(Comparator.comparing(StagePlan::getStageNo));
            int stagePlanSize = stagePlanList.size();
            for (StagePlan stagePlan : stagePlanList) {
                BigDecimal actualRepaidTotalAmount = new BigDecimal(stagePlan.getPrincipal());
                int actualRepaidInterest = 0;
                int actualRepaidPenalty = 0;
                int actualRepaidFee = 0;
                int actualEarllySettleFee = 0;
                int actualWarrantyFee = 0;
                if (isBeginStage(stagePlan, stagePlanSize)) {
                    // 提前结清首期
                    actualRepaidInterest = interest.intValue();
                    actualRepaidPenalty = penalty.intValue();
                    actualRepaidFee = repaidFeeInt;
                    actualEarllySettleFee = earlySettleFee.intValue();
                    actualWarrantyFee = warrantyFee.intValue();
                    // 首期还款总额 = 还款总额 - 除提前结清首期外，剩余期数本金和
                    actualRepaidTotalAmount = totalAmount.subtract(new BigDecimal(exceptFirstPrincipalTotal));
                }
                RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                        .transId(transId)
                        .transDate(transDate)
                        .totalAmount(actualRepaidTotalAmount)
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .reconType(context.getReconType())
                        // 实还本金
                        .actualRepaidPrincipal(stagePlan.getPrincipal())
                        // 实还利息
                        .actualRepaidInterest(actualRepaidInterest)
                        // 实还罚息
                        .actualRepaidPenalty(actualRepaidPenalty)
                        // 实还提前结清手续费
                        .actualRepaidBreachEarlySettle(actualEarllySettleFee)
                        // 实还担保费
                        .actualRepaidCharge(actualWarrantyFee)
                        // 实还手续费
                        .actualRepaidFee(actualRepaidFee)
                        .build();
                lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
            }
        } else {
            RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                    .transId(transId)
                    .transDate(transDate)
                    .totalAmount(totalAmount)
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(curLine)
                    .stage(stageNo)
                    .reconType(context.getReconType())
                    // 实还本金
                    .actualRepaidPrincipal(principle.intValue())
                    // 实还利息
                    .actualRepaidInterest(interest.intValue())
                    // 实还罚息
                    .actualRepaidPenalty(penalty.intValue())
                    // 实还提前结清手续费
                    .actualRepaidBreachEarlySettle(earlySettleFee.intValue())
                    // 实还担保费
                    .actualRepaidCharge(warrantyFee.intValue())
                    // 实还手续费
                    .actualRepaidFee(repaidFeeInt)
                    .build();
            lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
        }

        return lists;
    }

    private BigDecimal yuan2Fen(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(yuan).movePointRight(2);
    }

    public Boolean isBeginStage(StagePlan stagePlan, Integer settleSize) {
        return stagePlan.getStageNo().equals(stagePlan.getTotalStage() - settleSize + 1);
    }

    private Integer getPrincipleTotalAfterStage(List<StagePlan> stagePlans) {
        int settleAdvanceFirstStage = stagePlans.get(0).getStageNo();
        return stagePlans.stream()
                .filter(v -> v.getStageNo() > settleAdvanceFirstStage)
                .mapToInt(StagePlan::getPrincipal).sum();
    }
}
