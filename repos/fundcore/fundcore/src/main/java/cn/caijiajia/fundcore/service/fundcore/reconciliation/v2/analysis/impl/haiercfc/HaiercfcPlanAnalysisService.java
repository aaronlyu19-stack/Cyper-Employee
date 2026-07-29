package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.haiercfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

/**
 * Created by huangshimin on 2021-07-30.
 */
@Service(value = "haiercfcPlanAnalysisService")
@Slf4j
public class HaiercfcPlanAnalysisService implements IAnalysisProcessService {

    private static final String HAIERCFC_PATH = "SHUHE/loancorejob/data/haierfenrun/daySettle/haierfenrun_%s";


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private StagePlanService stagePlanService;

    private ThreadLocal<Map<String, JSONObject>> jsonObjectThreadLocal = ThreadLocal.withInitial(() -> Maps.<String, JSONObject>newHashMap());

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        Map<String, JSONObject> objectMap = jsonObjectThreadLocal.get();
        StringBuilder fileContent = new StringBuilder();

        String currentDate = null;

        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();

                List<String> item = Splitter.on("<#>").splitToList(fileLine);

                if ("0".equals(item.get(3))) continue;

                if (StringUtils.isBlank(currentDate)) {
                    currentDate = item.get(20);
                }

                String loanNo = item.get(1);
                StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
                if (order == null || StringUtils.isBlank(fileLine)) {
                    log.warn("海尔还款计划订单不存在:{}", loanNo);
                    continue;
                }

                RepayPlanStoreResult.RepayPlan repayPlan = covertRepayPlan(item, order);
                JSONArray fundPlan;
                if (objectMap.containsKey(loanNo)) {
                    // 如果之前已经存在同一笔订单的分期，就直接添加
                    fundPlan = objectMap.get(loanNo).getJSONArray("list");
                } else {
                    // 不存在则重新添加
                    fundPlan = new JSONArray();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("loanNo", loanNo);
                    jsonObject.put("list", fundPlan);
                    objectMap.put(loanNo, jsonObject);
                }
                fundPlan.add(repayPlan);

                fileContent.append(buildLoanRepayPlanfile(item, order)).append(CommonConstant.LINE_SEPERATOR);
            }
        } finally {
            jsonObjectThreadLocal.remove();
        }

        String fileName = String.format(HAIERCFC_PATH, StringUtils.isBlank(currentDate) ? DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD) : currentDate);
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(fileName,
                ReconciliationConstant.TYPE_SYNC_STAGE_PLAN, fileContent.toString().trim())) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }

        return Lists.newArrayList(objectMap.values());
    }

    private String buildLoanRepayPlanfile(List<String> item, StageOrder order) {
        StringBuilder builder = new StringBuilder();

        // 应还本金
        Integer shdPrincipal = MoneyUtil.yuan2Fen(new BigDecimal(item.get(7)));
        // 应还利息
        Integer shdInterest = MoneyUtil.yuan2Fen(new BigDecimal(item.get(9)));
        // 应还罚息
        Integer shdPenalty = MoneyUtil.yuan2Fen(new BigDecimal(item.get(12)));
        // 减免利息
        Integer freeInterest = MoneyUtil.yuan2Fen(new BigDecimal(item.get(11)));
        // 减免罚息
        Integer freePenalty = MoneyUtil.yuan2Fen(new BigDecimal(item.get(14)));
        // 应还提前还款手续费
        Integer shdFee = MoneyUtil.yuan2Fen(new BigDecimal(item.get(15)));
        // 减免提前还款手续费
        Integer freeFee = MoneyUtil.yuan2Fen(new BigDecimal(item.get(17)));
        // 总的应还金额
        Integer shdRepayAmt = shdPrincipal + shdInterest + shdPenalty + shdFee - freeInterest - freePenalty - freeFee;

        return builder.append(order.getStageOrderNo()).append(SPLIT_SYMBOL_2)
                // 分期号
                .append(item.get(3)).append(SPLIT_SYMBOL_2)
                // 订单状态
                .append(order.getHbStatus()).append(SPLIT_SYMBOL_2)
                // 分期状态
                .append("1".equals(item.get(5)) ? BankPlanStatusEnum.PAY_OFF.name() : BankPlanStatusEnum.LENDING.name()).append(SPLIT_SYMBOL_2)
                // 应还款日
                .append(item.get(4).replace("-", "")).append(SPLIT_SYMBOL_2)
                // 结清日期
                .append("1".equals(item.get(5)) ? item.get(6).substring(0, 8) : "").append(SPLIT_SYMBOL_2)
                // 应还金额
                .append(shdRepayAmt).append(SPLIT_SYMBOL_2)
                // 应还本金
                .append(shdPrincipal).append(SPLIT_SYMBOL_2)
                // 应还利息
                .append(shdInterest - freeInterest).append(SPLIT_SYMBOL_2)
                // 应还罚息
                .append(shdPenalty - freePenalty).append(SPLIT_SYMBOL_2)
                // 应还费用金额
                .append(0).append(SPLIT_SYMBOL_2)
                // 应还违约金
                .append(0).append(SPLIT_SYMBOL_2)
                // 应还提前结清手续费
                .append(MoneyUtil.yuan2Fen(new BigDecimal(item.get(15))) - MoneyUtil.yuan2Fen(new BigDecimal(item.get(17)))).append(SPLIT_SYMBOL_2)
                // 已还本金
                .append(MoneyUtil.yuan2Fen(new BigDecimal(item.get(8)))).append(SPLIT_SYMBOL_2)
                // 已还利息
                .append(MoneyUtil.yuan2Fen(new BigDecimal(item.get(10)))).append(SPLIT_SYMBOL_2)
                // 已还罚息
                .append(MoneyUtil.yuan2Fen(new BigDecimal(item.get(13)))).append(SPLIT_SYMBOL_2)
                // 已还费用金额
                .append(0).append(SPLIT_SYMBOL_2)
                // 已还违约金
                .append(0).append(SPLIT_SYMBOL_2)
                // 已还提前结清手续费
                .append(MoneyUtil.yuan2Fen(new BigDecimal(item.get(16))))
                .toString();
    }

    private RepayPlanStoreResult.RepayPlan covertRepayPlan(List<String> item, StageOrder order) {
        Date repaySuccessDate = StringUtils.isNotBlank(item.get(6)) ? DateUtils.stringToDate(item.get(6).substring(0, 8), DateStyle.YYYYMMDD) : new Date();
        // 已还本金
        Integer paidPrincipal = MoneyUtil.yuan2Fen(new BigDecimal(item.get(8)));
        // 已还利息
        Integer paidInterest = MoneyUtil.yuan2Fen(new BigDecimal(item.get(10)));
        // 已还罚息
        Integer paidPenalty = MoneyUtil.yuan2Fen(new BigDecimal(item.get(13)));
        // 已还提前还款手续费
        Integer paidFee = MoneyUtil.yuan2Fen(new BigDecimal(item.get(16)));
        // 总的应还金额
        Integer paidRepayAmt = paidPrincipal + paidInterest + paidPenalty + paidFee;

//        if (Integer.valueOf(item.get(3)).equals(order.getTotalStage()) && "1".equals(item.get(5)) && BankPlanStatusEnum.LENDING.name().equals(order.getHbStatus())) {
//            StageOrder updateOrder = new StageOrder();
//            updateOrder.setId(order.getId());
//            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
//            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
//            updateOrder.setFundRepayTime(repaySuccessDate);
//            stageOrderService.updateByPrimaryKeySelective(updateOrder);
//        }

        return RepayPlanStoreResult.RepayPlan.builder()
                .currentStatus("1".equals(item.get(5)) ? BankPlanStatusEnum.PAY_OFF : BankPlanStatusEnum.LENDING)
                .stageNo(Integer.valueOf(item.get(3)))
                .repaySuccessDate(repaySuccessDate)
                .paidAmount(paidRepayAmt)
                .interest(MoneyUtil.yuan2Fen(new BigDecimal(item.get(9))))
                .principal(MoneyUtil.yuan2Fen(new BigDecimal(item.get(7))))
                .damageFee(MoneyUtil.yuan2Fen(new BigDecimal(item.get(12))))
                .fee(MoneyUtil.yuan2Fen(new BigDecimal(item.get(15))))
                .build();
    }


    @Override
    public void process(JSONObject jsonObject) {
        String loanNo = jsonObject.getString("loanNo");
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);

        List<StagePlan> planList = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());


        List<RepayPlanStoreResult.RepayPlan> repayPlans = jsonObject.getJSONArray("list").toJavaList(RepayPlanStoreResult.RepayPlan.class);
        RepayPlanStoreResult.RepayPlan fundPlan;
        for (StagePlan stagePlan : planList) {
            Optional<RepayPlanStoreResult.RepayPlan> first = repayPlans.stream().filter(plan ->
                    plan.getStageNo().equals(stagePlan.getStageNo()))
                    .findFirst();
            if (first.isPresent()) {
                fundPlan = first.get();
            } else {
                log.warn("海尔还款文件中存在不一致的分期:{}", order.getStageOrderNo());
                continue;
            }

            // 如果资方状态已经是payoff并且已记录实际还款金额，就不用继续同步。
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) && stagePlan.getActualAmount() != null)
                continue;


            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(stagePlan.getId());
            updatePlan.setActualAmount(fundPlan.getPaidAmount());
            updatePlan.setDamageFee(fundPlan.getDamageFee());
            updatePlan.setFee(fundPlan.getFee());
//            if (BankPlanStatusEnum.PAY_OFF.equals(repayPlan.getCurrentStatus())) {
//                stagePlan.setHbStatus(BankPlanStatusEnum.PAY_OFF.name());
//                stagePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.name());
//                stagePlan.setHbRepaidTime(repayPlan.getRepaySuccessDate());
//                stagePlan.setFundRepaidTime(repayPlan.getRepaySuccessDate());
//            }
            stagePlanService.updateStagePlanSelective(updatePlan);
        }


    }
}
