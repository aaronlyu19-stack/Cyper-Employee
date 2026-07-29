package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.LINE_SEPERATOR;

/**
 * 中诚信托借据信息上传服务
 *
 * @author huchen
 * @date 2025/08/30
 */
@Service
@Slf4j
public class ZCTRUSTLoanInfoUploadService {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    private static final String CONTENT_TYPE = ".csv";
    private static final String FILE_NAME = "zctrust/loan/info/%s";

    /**
     * 获取中诚信托状态发生变更所有还款计划
     * 1、当天发生了债转的数据
     *
     * @return
     */
    public void executeJob() {
        List<RepayPlanItemBo> repayPlans = getCurrentDebitRepayPLan();
        if (CollectionUtils.isEmpty(repayPlans)) {
            log.info("没有中诚信托状态发生变更的订单");
            // 上传一个空文件
            uploadEmptyFile(String.format(FILE_NAME, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)));
            return;
        }
        // 执行文件的过滤组装操作
        List<String> contentList = doBuildBatchFileContent(repayPlans);
        // 将list<Sting>换行存储
        String fileContent = String.join(LINE_SEPERATOR, contentList);
        uploadFile(fileContent, String.format(FILE_NAME, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)));
    }


    /**
     * 构建文件内容
     *
     * @param repayPlans 偿还计划
     * @return {@link List }<{@link String }>
     */
    private List<String> doBuildBatchFileContent(List<RepayPlanItemBo> repayPlans) {
        List<String> lines = new ArrayList<>();
        Map<String, List<RepayPlanItemBo>> resultMap = repayPlans.stream().collect(Collectors.groupingBy(RepayPlanItemBo::getStageOrderNo));
        resultMap.forEach((stageOrderNo, repayPlanList) -> {
            try {
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
                if (stageOrder == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
                }
                // 获取中诚信托债转后的分期借据
                List<RepayPlanItemBo> debtTransferInRepayPlanLists = repayPlanList.stream().filter(repayPlan -> Objects.equals(repayPlan.getDebtTransferLabel(), DebtTransferLabelEnum.TRANSFER_IN.name()))
                        .collect(Collectors.toList());
                // 获取所有未逾期的分期
                List<RepayPlanItemBo> noOverdueRepayPlanList = repayPlanList.stream().filter(repayPlan -> {
                    Date repayTime = repayPlan.getHbRepaidTime();
                    if (repayTime == null) {
                        repayTime = new Date();
                    }
                    return Objects.equals(repayPlan.getFundStatus(), ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                            && DateUtils.compareDate(repayTime, repayPlan.getAgreedRepayDate()) <= 0;
                }).collect(Collectors.toList());
                // 获取所有逾期已还的分期
                List<RepayPlanItemBo> overduePayOffRepayPlanList = repayPlanList.stream().filter(repayPlan -> {
                    Date repayTime = repayPlan.getHbRepaidTime();
                    if (repayTime == null) {
                        repayTime = new Date();
                    }
                    return Objects.equals(repayPlan.getFundStatus(), ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                            && DateUtils.compareDate(repayTime, repayPlan.getAgreedRepayDate()) > 0;
                }).collect(Collectors.toList());
                // 获取所有逾期分期
                List<RepayPlanItemBo> overRepayPlanList = repayPlanList.stream().filter(repayPlanItemBo -> {
                    Date repayTime = repayPlanItemBo.getHbRepaidTime();
                    if (repayTime == null) {
                        repayTime = new Date();
                    }
                    return DateUtils.compareDate(repayTime, repayPlanItemBo.getAgreedRepayDate()) > 0;
                }).collect(Collectors.toList());
                // 获取最大的还款计划
                RepayPlanItemBo maxRepayPlan = debtTransferInRepayPlanLists.stream().max(Comparator.comparingInt(RepayPlanItemBo::getStageNo)).orElse(null);
                // 获取最小的还款计划 (发生债转的分期)
                RepayPlanItemBo minRepayPlan = debtTransferInRepayPlanLists.stream().min(Comparator.comparingInt(RepayPlanItemBo::getStageNo)).orElse(null);
                if (maxRepayPlan == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "分期计划有误" + stageOrderNo);
                }
                lines.add(buildLine(stageOrder, maxRepayPlan, minRepayPlan, noOverdueRepayPlanList,
                        overduePayOffRepayPlanList, overRepayPlanList, debtTransferInRepayPlanLists));
            } catch (Exception e) {
                log.warn("ZctrustRepayFileAnalysisService,订单{},组装数据异常", stageOrderNo, e);
            }
        });
        return lines;

    }


    /**
     * 构建线
     *
     * @param stageOrder 订单表
     * @param maxRepayPlan 最高还款计划
     * @param minRepayPlan 最低还款计划
     * @param noOverdueRepayPlanList 无逾期还款计划清单
     * @param overduePayOffRepayPlanList 逾期还款还款计划清单
     * @param overRepayPlanList 超额偿还计划列表
     * @param debtTransferInRepayPlanLists 偿还计划列表中债务转移
     * @return {@link String }
     */
    private String buildLine(StageOrder stageOrder, RepayPlanItemBo maxRepayPlan, RepayPlanItemBo minRepayPlan,
                             List<RepayPlanItemBo> noOverdueRepayPlanList, List<RepayPlanItemBo> overduePayOffRepayPlanList,
                             List<RepayPlanItemBo> overRepayPlanList, List<RepayPlanItemBo> debtTransferInRepayPlanLists) {
        StringBuilder stringBuilder = new StringBuilder();
        // 业务日期
        appendLine(DateUtils.dateToString(new DateTime().plusDays(-1).toDate(), DateStyle.YYYY_MM_DD), stringBuilder);
        // 借据号
        appendLine(stageOrder.getLoanReceiptNo(), stringBuilder);
        // 借据金额
        appendLine(MoneyUtil.fen2YuanString(stageOrder.getAmount()), stringBuilder);
        // 借据开始日期
        appendLine(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD), stringBuilder);
        // 借据到期日期
        appendLine(DateUtils.dateToString(maxRepayPlan.getAgreedRepayDate(), DateStyle.YYYYMMDD), stringBuilder);
        // 当前所在的期次
        appendLine(String.valueOf(minRepayPlan.getStageNo()), stringBuilder);
        // 总期数
        appendLine(String.valueOf(stageOrder.getTotalStage()), stringBuilder);
        // 借据状态 (当天发生债转的数据只能是正常)
        appendLine("nor", stringBuilder);
        // 放款日期
        appendLine(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD), stringBuilder);
        // 结清日期
        appendLine("", stringBuilder);
        // 正常本金余额
        appendLine(MoneyUtil.fen2YuanString(debtTransferInRepayPlanLists.stream().filter(plan -> plan.getDuePrincipal() != null).mapToInt(RepayPlanItemBo::getDuePrincipal).sum()), stringBuilder);
        // 逾期本金余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 正常利息余额
        appendLine(MoneyUtil.fen2YuanString(debtTransferInRepayPlanLists.stream().filter(plan -> plan.getDueInterest() != null).mapToInt(RepayPlanItemBo::getDueInterest).sum()), stringBuilder);
        // 逾期利息余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 本罚余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 利罚余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 费用余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 费用罚息余额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 本金已还
        appendLine(MoneyUtil.fen2YuanString(noOverdueRepayPlanList.stream().filter(plan -> plan.getRepaidPrincipal() != null).mapToInt(RepayPlanItemBo::getRepaidPrincipal).sum()), stringBuilder);
        // 逾期本金已还
        appendLine(MoneyUtil.fen2YuanString(overduePayOffRepayPlanList.stream().filter(plan -> plan.getRepaidPrincipal() != null).mapToInt(RepayPlanItemBo::getRepaidPrincipal).sum()), stringBuilder);
        // 利息已还
        appendLine(MoneyUtil.fen2YuanString(noOverdueRepayPlanList.stream().filter(plan -> plan.getRepaidInterest() != null).mapToInt(RepayPlanItemBo::getRepaidInterest).sum()), stringBuilder);
        // 逾期利息已还
        appendLine(MoneyUtil.fen2YuanString(overduePayOffRepayPlanList.stream().filter(plan -> plan.getRepaidInterest() != null).mapToInt(RepayPlanItemBo::getRepaidInterest).sum()), stringBuilder);
        // 本罚已还
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 利罚已还
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 其他费用已还
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 结清方式
        appendLine("", stringBuilder);
        // 本金减免金额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 利息减免金额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 本罚减免金额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 利罚减免金额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 其他费用减免金额
        appendLine(MoneyUtil.fen2YuanString(0), stringBuilder);
        // 逾期天数
        appendLine("0", stringBuilder);
        // 逾期次数
        appendLine(String.valueOf(overRepayPlanList.size()), stringBuilder);
        // 累计逾期天数
        appendLine(String.valueOf(getCumulativeOverDay(overRepayPlanList)), stringBuilder);
        // 五级分类
        appendLine("正常", stringBuilder);
        // 扩展字段1
        appendLine("", stringBuilder);
        // 扩展字段2
        return stringBuilder.toString();
    }


    /**
     * 获取累计逾期天数
     *
     * @return String
     */
    private int getCumulativeOverDay(List<RepayPlanItemBo> overRepayPlanList) {
        AtomicInteger cumulativeOverDay = new AtomicInteger();
        overRepayPlanList.forEach(repayPlanItemBo -> {
            Date repayTime = repayPlanItemBo.getHbRepaidTime();
            // 获取还款时间
            if (repayTime == null) {
                repayTime = new Date();
            }
            // 代偿后取代偿的日期
            if (repayPlanItemBo.getFundRepaidTime() != null) {
                repayTime = repayPlanItemBo.getFundRepaidTime();
            }
            // 获取逾期天数 需要还款时间大于还款日
            int overDay = DateUtils.compareDate(repayTime, repayPlanItemBo.getAgreedRepayDate()) > 0
                    ? DateUtils.getDayDiff(repayTime, repayPlanItemBo.getAgreedRepayDate()) : 0;

            cumulativeOverDay.addAndGet(overDay);
        });
        return cumulativeOverDay.get();
    }


    /**
     * 追加行
     * @param str 字符串
     * @param stringBuilder 字符串构建器
     */
    private static void appendLine(String str, StringBuilder stringBuilder) {
        stringBuilder.append(str).append("|");
    }

    private void uploadFile(String fileContent, String fileName) {
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(fileName, CONTENT_TYPE, fileContent.trim())) {
            log.warn("上传S3失败");
        }
        log.info("上传文件成功,路径：{}", fileName);
    }

    public void uploadEmptyFile(String fileName) {
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(fileName, CONTENT_TYPE, "")) {
            log.warn("上传S3失败");
        }
        log.info("上传文件成功,路径：{}", fileName);
    }

    /**
     * 获取还款计划
     *
     * @return {@link List }<{@link RepayPlan }>
     */
    private List<RepayPlanItemBo> getCurrentDebitRepayPLan() {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andFundEqualTo(BankEnum.ZCTRUST.name())
                // 查询当天发生债转的数据
                .andCreatedAtBetween(new DateTime().withTimeAtStartOfDay().toDate(), new DateTime().plusDays(1).withTimeAtStartOfDay().toDate());
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listByExample(repayPlanExample);
        return CollectionUtils.isEmpty(repayPlanItemBos) ? null : repayPlanItemBos;
    }


}
