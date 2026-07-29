package cn.caijiajia.fundcore.job.repay.bank.yillion;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.domain.RepayDetailLogExample;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@SupportBank(BankEnum.YILLION)
public class YillionBuyBackFileAnalysisService extends AbstractBuyBackFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;

    private static final String PRODUCT_ID = "YILHUANB";

    private static final String ADV_SETTLE = "ADV_SETTLE";
    private static final String REPAY_CURR = "REPAY_CURR";
    private static final String OVER_DUE_REPAY = "OVER_DUE_REPAY";

    private static final List<String> assetId = Arrays.asList("YILLION_ZHX_YXDD","YLYXBANK_ZHX");

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<String> resultList = new ArrayList<>();
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = getRepayDetailLogs(bank, executeDate);
        Map<String, List<RepayDetailLogWithBLOBs>> stringListMap = repayDetailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLogWithBLOBs::getStageOrderNo));
        stringListMap.entrySet().stream().map(entry -> {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(entry.getKey());
            try {
                List<RepayDetailLogWithBLOBs> stagePlanList = entry.getValue().stream().sorted(Comparator.comparing(RepayDetailLogWithBLOBs::getStageNo)).collect(Collectors.toList());
                // 正常、逾期、提前结清
                StagePlan isAdvanceSettle = settleAdvanceByRepayDetailLog(stagePlanList, stageOrder);
                if (isAdvanceSettle != null) {
                    resultList.add(buildAdvanceResult(stageOrder, entry.getValue(), isAdvanceSettle));
                } else {
                    for (RepayDetailLogWithBLOBs repayDetailLog : entry.getValue()) {
                        // 判断是否有相同的期数号 如果有 说明是部分还款
                        if (entry.getValue().stream().map(RepayDetailLogWithBLOBs::getStagePlanNo).count() > 1) {
                            // 应还担保费等于各期数之和
                            BigDecimal guraAmt = MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(RepayDetailLogWithBLOBs::getWarrantyFee).sum());
                            BigDecimal schdAmt = MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(RepayDetailLogWithBLOBs::getRepayAmount).sum());
                            resultList.add(buildResult(repayDetailLog, stagePlanService.getStagePlanByStagePlanNo(repayDetailLog.getStagePlanNo()), stageOrder, guraAmt, schdAmt));
                        } else {
                            resultList.add(buildResult(repayDetailLog, stagePlanService.getStagePlanByStagePlanNo(repayDetailLog.getStagePlanNo()), stageOrder, null, null));
                        }

                    }
                }
                return true;
            } catch (Exception e) {
                log.warn("{}订单亿联贷后数据生成错误！错误信息{}",JSONObject.toJSONString(stageOrder),e);
                return null;
            }
        }).collect(toList());
        return resultList;
    }

    /**
     * 获取用户实际还款信息
     *
     * @param bank
     * @param execDt
     * @return
     */
    public List<RepayDetailLogWithBLOBs> getRepayDetailLogs(String bank, Date execDt) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria().andCreatedAtBetween(execDt, new DateTime(execDt).plusDays(1).toDate())
                .andAssetIdNotIn(assetId);
        List<RepayDetailLogWithBLOBs> repayDetailLogList = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
        return repayDetailLogList;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(Collections.singletonList(orderPlusStageNo)).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }


    public String buildAdvanceResult(StageOrder stageOrder, List<RepayDetailLogWithBLOBs> repayDetailLogs, StagePlan stagePlan) {
        // 最后一期
        RepayDetailLogWithBLOBs repayDetailLog = repayDetailLogs.get(repayDetailLogs.size() - 1);
        Integer stageNo = repayDetailLog.getStageNo();
        StringBuilder sb = new StringBuilder();
        // 实际还款日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        // 产品编码
        sb.append(PRODUCT_ID).append("|").append("|");
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        // 还款期数号
        sb.append(stageNo).append("|");
        // 贷款本金
        sb.append(MoneyUtil.fen2Yuan(stageOrder.getAmount())).append("|");
        // 到期日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        // 结清日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        // 应还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getPrinciple).sum())).append("|");
        // 应还利息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getInterest).sum())).append("|");
        // 应还罚息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getFee).sum())).append("|");
        // 应还担保费
        sb.append("0").append("|");
        // 信用评估费
        sb.append("0").append("|");
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getPrepaymentFee).sum())).append("|");
        // 其他费用
        sb.append("0").append("|");
        // 应还总金额
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getRepayAmount).sum())).append("|");
        // 实还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getPrinciple).sum())).append("|");
        // 实还利息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getInterest).sum())).append("|");
        // 实还罚息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getFee).sum())).append("|");
        // 实还担保费
        sb.append("0").append("|");
        // 信用评估费
        sb.append("0").append("|");
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getPrepaymentFee).sum())).append("|");
        // 其他费用
        sb.append("0").append("|");
        // 实还总金额
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLogWithBLOBs::getRealRepayAmount).sum())).append("|");
        // 还款类型
        sb.append(ADV_SETTLE).append("|");
        // 实还日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        // 利息利率
        sb.append(getRealRate(stageOrder.getInterestRate())).append("|");
        // 罚息利率
        sb.append("0.2399");
        return sb.toString();
    }

    public String buildResult(RepayDetailLogWithBLOBs repayDetailLog, StagePlan stagePlan, StageOrder stageOrder, BigDecimal guraAmt, BigDecimal schdAmt) {
        Integer stageNo = repayDetailLog.getStageNo();
        StringBuilder sb = new StringBuilder();
        // 实际还款日期
        sb.append(DateUtils.dateToString(repayDetailLog.getCreatedAt(), DateStyle.YYYYMMDD)).append("|");
        // 产品编码
        sb.append(PRODUCT_ID).append("|").append("|");
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        // 还款期数号
        sb.append(stageNo).append("|");
        // 贷款本金
        sb.append(MoneyUtil.fen2Yuan(stageOrder.getAmount())).append("|");
        // 到期日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        // 结清日期
        sb.append("|");
        // 应还本金
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append("|");
        // 应还利息
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append("|");
        // 应还罚息
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getDamageFee())).append("|");
        // 应还担保费
        sb.append("0").append("|");
        // 信用评估费
        sb.append("0").append("|");
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getPrepaymentFee())).append("|");
        // 其他费用
        sb.append("0").append("|");
        if (schdAmt != null) {
            sb.append(schdAmt).append("|");
        } else {
            // 应还总金额
            sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getRepayAmount())).append("|");
        }
        // 实还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getPrinciple())).append("|");
        // 实还利息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getInterest())).append("|");
        // 实还罚息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getFee())).append("|");
        // 实还担保费
        sb.append("0").append("|");
        // 信用评估费
        sb.append("0").append("|");
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getPrepaymentFee())).append("|");
        // 其他费用
        sb.append("0").append("|");
        // 实还总金额
        sb.append(MoneyUtil.fen2Yuan(repayDetailLog.getRealRepayAmount())).append("|");
        // 还款类型
        sb.append(new DateTime(stagePlan.getHbRepaidTime()).isAfter(new DateTime(stagePlan.getRepayDate())) ? OVER_DUE_REPAY : REPAY_CURR).append("|");
        // 实还日期
        sb.append(DateUtils.dateToString(repayDetailLog.getCreatedAt(), DateStyle.YYYYMMDD)).append("|");
        // 利息利率
        sb.append(getRealRate(stageOrder.getInterestRate())).append("|");
        // 罚息利率
        sb.append("0.2399");

        return sb.toString();
    }


    @Override
    public String analysis(String bank, String orderPlusStageNo, Map<String, Object> ext) {
        return null;
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return getFileFirstLine(fileTransferBo);
    }

    /**
     * 文件首行
     *
     * @param fileTransferBo
     * @return
     */
    private String getFileFirstLine(FileTransferBo fileTransferBo) {
        StringBuilder fileFirstLine = new StringBuilder();
        fileFirstLine.append("TOTAL_COUNT").append("|");
        // 总记录
        fileFirstLine.append(fileTransferBo.getContentLineNum());
        return fileFirstLine.toString();
    }

    /**
     * 是否提前结清
     *
     * @param repayDetailLogs
     * @return
     */
    public StagePlan settleAdvanceByRepayDetailLog(List<RepayDetailLogWithBLOBs> repayDetailLogs,StageOrder stageOrder) {
        RepayDetailLogWithBLOBs repayDetailLog = repayDetailLogs.get(repayDetailLogs.size() - 1);
        Integer stageNo = repayDetailLog.getStageNo();
        StagePlan lastStagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(),stageNo);
        if (BankPlanStatusEnum.LENDING.name().equals(lastStagePlan.getHbStatus())){
            return null;
        }
        return stageNo.equals(stageOrder.getTotalStage()) &&
                stagePlanService.isRepayAdvanceAfterRepayByHb(lastStagePlan) ? lastStagePlan : null;
    }

    private String getRealRate(BigDecimal interestRate) {
        return interestRate.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP).toString();
    }
}
