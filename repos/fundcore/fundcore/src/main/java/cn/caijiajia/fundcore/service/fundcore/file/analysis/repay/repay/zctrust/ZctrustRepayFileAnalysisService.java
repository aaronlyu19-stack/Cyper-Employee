package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.zctrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 中诚信托 还款入账文件生成
 *
 * @auth ：majc
 * @date ：2025/7/7
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZCTRUST)
public class ZctrustRepayFileAnalysisService extends AbstractRepayAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;


    /**
     * 获取还款、代偿的分期数据，组装列表，返回以便于生成文件
     *
     * @param bank        银行名称，用于筛选交易日志
     * @param executeDate 执行日期，用于筛选交易日志
     * @return 返回包含汇总结果的列表，如果无数据则返回null
     * <p>
     * 该方法从交易日志中筛选出特定银行和日期的成功交易，
     * 计算总金额并组装每个交易的详细信息为JSON格式的列表
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {

        // 获取正常还款的分期计划
        List<RepayPlanItemBo> readRepayPlan = getNormalRepayPlanItemBos(bank, executeDate);

        // 查询需要代偿的数据
        List<RepayPlanItemBo> marginPlans = getMarginPlans(bank, executeDate);

        // 标记代偿订单
        Set<String> marginOrderNos = marginPlans.stream().map(RepayPlanItemBo::getStageOrderNo).collect(Collectors.toSet());

        // 构建代偿文件行
        List<String> contentList = marginPlans.stream().map(a -> buildContentList(executeDate, a, true)).collect(Collectors.toList());
        // 构建正常还款文件行 排除代偿数据
        contentList.addAll(readRepayPlan.stream().filter(a -> !marginOrderNos.contains(a.getStageOrderNo())).map(a -> buildContentList(executeDate, a, false)).collect(Collectors.toList()));

        // 创建组装结果对象，包含总金额和内容列表
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        // 返回包含单次组装结果JSON字符串的列表
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }


    /**
     * 获取正常还款的分期计划
     *
     * @param bank        资方
     * @param executeDate 业务日期
     * @return 分期计划
     */
    private List<RepayPlanItemBo> getNormalRepayPlanItemBos(String bank, Date executeDate) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andFundRepaidTimeBetween(new DateTime(executeDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(executeDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andActualLabelIsNull()
                .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.TRANSFER_IN.name())
                .andFundEqualTo(bank);
        // 昨日还款的分期计划
        List<RepayPlanItemBo> readRepayPlan = repayPlanService.listByExample(repayPlanExample);
        return Optional.ofNullable(readRepayPlan).orElse(new ArrayList<>());
    }

    private String buildContentList(Date executeDate, RepayPlanItemBo repayPlanItemBo, boolean isMargin) {
        try {
            StringBuilder stringBuilder = new StringBuilder();

            // 订单信息
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayPlanItemBo.getStageOrderNo());
            CardVo cardInfo = null;
            TransLog transLog = null;
            Integer principal = repayPlanItemBo.getDuePrincipal();
            Integer interest = repayPlanItemBo.getDueInterest();
            if (!isMargin) {
                // 查询昨日的还款记录，如果有成功，并且扣款渠道是资方，根据期次判断符合条件的。就是线上扣款
                List<TransLog> transLogs = transLogService.listTransLogByStageRange(repayPlanItemBo.getStageOrderNo(), BankEnum.ZCTRUST.name(), repayPlanItemBo.getStageNo());
                transLog = transLogs.stream().filter(log -> BankEnum.ZCTRUST.name().equals(log.getDeductChannel())).findFirst().orElse(null);

                if (transLog != null) {
                    cardInfo = obtainCardService.getCardInfo(transLog.getCardNo());
                }
                StandRepayDetailLogBo standRepayDetailLog = fundStandRepayDetailLogService.getStandRepayDetailLog(order.getStageOrderNo(), repayPlanItemBo.getStageNo());
                principal = standRepayDetailLog.getActualRepaidPrincipal();
                interest = standRepayDetailLog.getActualRepaidInterest();
            }
            // 业务日期
            appendLine(DateUtils.dateToString(executeDate, DateStyle.YYYYMMDD), stringBuilder);
            // 借据号
            appendLine(order.getLoanReceiptNo(), stringBuilder);
            // 期次
            appendLine(repayPlanItemBo.getStageNo().toString(), stringBuilder);
            if (isMargin) {
                // 交易时间
                appendLine(DateUtils.dateToString(executeDate, DateStyle.YYYY_MM_DD_HH_MM_SS), stringBuilder);
            } else {
                // 交易时间
                appendLine(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS), stringBuilder);
            }
            // 交易流水号
            appendLine(transLog != null ? transLog.getSerialNo() : UUID.randomUUID().toString(), stringBuilder);
            // 本金
            appendLine(MoneyUtil.fen2YuanString(principal), stringBuilder);
            // 利息
            appendLine(MoneyUtil.fen2YuanString(interest), stringBuilder);
            // 本金罚息
            appendLine("0", stringBuilder);
            // 利息罚息
            appendLine("0", stringBuilder);
            // 其他费用
            appendLine("0", stringBuilder);
            // 本金 实收
            appendLine(MoneyUtil.fen2YuanString(principal), stringBuilder);
            // 利息 实收
            appendLine(MoneyUtil.fen2YuanString(interest), stringBuilder);
            // 本金罚息 实收
            appendLine("0", stringBuilder);
            // 利息罚息 实收
            appendLine("0", stringBuilder);
            // 其他费用 实收
            appendLine("0", stringBuilder);
            // 还款账户开户机构
            appendLine(cardInfo != null ? cardInfo.getBankName() : "", stringBuilder);
            // 还款账户编号
            appendLine(cardInfo != null ? cardInfo.getCardNo() : "", stringBuilder);
            // 还款账户类型
            // 1：银行卡还款
            // 2：支付机构账户还款
            appendLine(cardInfo != null ? "1" : "2", stringBuilder);
            // 还款方式
            // 1：线上 2：线下 3：代偿
            if (isMargin) {
                appendLine("3", stringBuilder);
            } else {
                appendLine(transLog == null ? "2" : "1", stringBuilder);
            }
            // 扩展字段 1
            appendLine("", stringBuilder);
            // 扩展字段 2 因为是空，所以无需 append
//        stringBuilder.append("")
            return stringBuilder.toString();
        } catch (Exception e) {
            log.warn("ZctrustRepayFileAnalysisService,{}",JSONObject.toJSONString(repayPlanItemBo),e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 追加行
     *
     * @param str           字符串
     * @param stringBuilder 字符串构建器
     */
    private static void appendLine(String str, StringBuilder stringBuilder) {
        stringBuilder.append(str).append("|");
    }

    /**
     * 获取符合代偿的分期计划
     *
     * @param bank   资方
     * @param execDt 业务日期
     * @return 分期计划
     */
    private List<RepayPlanItemBo> getMarginPlans(String bank, Date execDt) {

        // 通过资金配置中心获取，代偿/回购天数配置
        String assetId = Optional.ofNullable(configs.getAssetIdByConfig()).map(map -> map.get(bank)).orElseGet(() -> fundConfigService.getRandomAssetId(bank));
        Integer incomePushDeadlineIntervalDays = null;
        try {
            incomePushDeadlineIntervalDays = fundConfigService.getIncomePushDeadlineIntervalDays(null, bank, assetId);
        } catch (Exception e) {
            log.warn("获取资金配置中心还款环节配置为空{}, {}", bank, assetId);
        }
        Integer gracePeriod = incomePushDeadlineIntervalDays;
        DateTime compensateEndDate = new DateTime(execDt)
                .withTimeAtStartOfDay().minusDays(gracePeriod);


        List<RepayPlanItemBo> marginPlanList = new ArrayList<>();
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {
            Date repayDate = compensateEndDate.minusDays(i).toDate();
            Date hbRepaidTime = new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate();
            // LENDING status condition
            RepayPlanExample repayPlanExampleByLending = new RepayPlanExample();
            repayPlanExampleByLending.createCriteria()
                    .andAgreedRepayDateEqualTo(repayDate)
                    .andFundEqualTo(bank)
                    .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.TRANSFER_IN.name())
                    .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());

            Optional.ofNullable(repayPlanService.listByExample(repayPlanExampleByLending)).ifPresent(a -> marginPlanList.addAll(a));

            // PAY_OFF status condition
            RepayPlanExample repayPlanExampleByPayOff = new RepayPlanExample();
            repayPlanExampleByPayOff.createCriteria()
                    .andAgreedRepayDateEqualTo(repayDate)
                    .andFundEqualTo(bank)
                    .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.TRANSFER_IN.name())
                    .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                    .andActualLabelIsNull()
                    .andHbRepaidTimeGreaterThanOrEqualTo(hbRepaidTime);

            Optional.ofNullable(repayPlanService.listByExample(repayPlanExampleByPayOff)).ifPresent(a -> marginPlanList.addAll(a));

        }


        return marginPlanList;
    }

    /**
     * 分析函数，用于根据银行信息分析证据
     * 此函数的目的是对提供的证据进行分析，尽管当前实现直接返回证据参数，
     * 但预留此函数是为了未来可能的分析逻辑扩展
     *
     * @param bank     银行名称，用于未来可能的银行特定分析逻辑
     * @param evidence 证据信息，需要被分析的数据
     * @return 返回分析后的证据信息当前直接返回输入的证据参数
     */
    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
