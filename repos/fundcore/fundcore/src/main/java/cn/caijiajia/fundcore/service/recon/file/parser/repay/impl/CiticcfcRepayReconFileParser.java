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
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 中信消金还款对账文件解析
 *
 * @Author wangjingyuan
 * @Date 2020/12/9 9:40 上午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CITICCFC)
public class CiticcfcRepayReconFileParser extends AbstractClearingRepayReconHandler {

    private static BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 解析文件内容
     * <p>
     * 1	支付流水号
     * 2	中信借据号
     * 3	还款日期
     * 4	还款总金额
     * 5	还款本金
     * 6	还款利息
     * 7	担保费
     * 8	中信消金应收总金额
     * 9	中信消金应收还款本金
     * 10	中信消金应收还款利息
     * 11	还呗应收总金额
     * 12	还呗应收担保费
     * 13	还款方式
     * 14	还款状态
     * 15	贷款产品名称
     * 16	扣款渠道
     * 17	还款罚息
     * 18	中信消金应收罚息
     * 19	是否新旧数据  Y新数据，N旧数据
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        // 拆分字符串
        List<String> strs = Splitter.on("|").splitToList(curLine);
        if (strs.size() != 19) {
            log.warn("对账内容格式错误:{}", curLine);
            return null;
        }
        // 是否新借据
        String isNewLoan = strs.get(18);
        // 还款状态
        String repayStatus = strs.get(13);
        // 新借据且还款状态为成功
        if ("Y".equalsIgnoreCase(isNewLoan) && "00000".equals(repayStatus)) {
            String repayNo = strs.get(0); // 支付流水号
            String loanNo = strs.get(1);  // 中信借据号
            String transDt = DateUtils.stringToString(strs.get(2), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);
            BigDecimal totalAmt = new BigDecimal(strs.get(7)).multiply(HUNDRED);

            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
            TransLog transLog = transLogService.queryTransLogBySerialNo(repayNo);
            if (transLog == null || !transLog.getStageOrderNo().equals(order.getStageOrderNo())) {
                log.warn("{}与订单信息不一致", curLine);
                return null;
            }
            // 单期还款
            if (transLog.getBeginStage().equals(transLog.getEndStage())) {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(loanNo)
                        .reconType(context.getReconType())
                        .stage(String.valueOf(transLog.getBeginStage()))
                        .transDate(transDt)
                        .totalAmount(totalAmt)
                        .principal(new BigDecimal(strs.get(8)).multiply(HUNDRED))
                        .transStatus(TransResultStatus.SUCCESS)
                        .actualRepaidPrincipal(MoneyUtil.yuan2Fen(strs.get(8)))
                        .actualRepaidInterest(MoneyUtil.yuan2Fen(strs.get(9)))
                        .originData(curLine)
                        .build();
                return Lists.newArrayList(JSONObject.parseObject(JSONObject.toJSONString(param)));
            } else {
                List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
                List<StagePlan> filteredPlans = stagePlans.stream()
//                        .filter(plan -> plan.getFundStatus().equals(StagePlanStatusEnum.LENDING.name()))
                        .sorted(Comparator.comparingInt(StagePlan::getStageNo).reversed())
                        .collect(toList());

                List<RepayReconInfo> lists = Lists.newArrayList();
                for (StagePlan stagePlan : filteredPlans) {
                    BigDecimal curPrincipal = new BigDecimal(stagePlan.getPrincipal());
                    if (totalAmt.compareTo(curPrincipal) < 0) {
                        break;
                    }
                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(loanNo)
                            .reconType(context.getReconType())
                            .stage(String.valueOf(stagePlan.getStageNo()))
                            .transDate(transDt)
                            .totalAmount(curPrincipal)
                            .principal(curPrincipal)
                            .actualRepaidPrincipal(stagePlan.getPrincipal())
                            .transStatus(TransResultStatus.SUCCESS)
                            .originData(curLine)
                            .build();
                    totalAmt = totalAmt.subtract(curPrincipal);
                    lists.add(param);
                }

                RepayReconInfo lastReconPlan = lists.get(lists.size() - 1);
                lastReconPlan.setTotalAmount(lastReconPlan.getTotalAmount().add(totalAmt));
                lastReconPlan.setActualRepaidInterest(totalAmt.intValue());

                return lists.stream().map(reconInfo -> JSONObject.parseObject(JSONObject.toJSONString(reconInfo))).collect(toList());
            }
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
