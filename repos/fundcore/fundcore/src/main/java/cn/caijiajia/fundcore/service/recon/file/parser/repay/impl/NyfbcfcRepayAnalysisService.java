package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2022-08-02.
 */
@Slf4j
@Service
public class NyfbcfcRepayAnalysisService implements IAnalysisProcessService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void process(JSONObject jsonObject) {
        String loanNo = jsonObject.getString(MarginReconConstant.LOAN_NO);
        Integer stageNo = jsonObject.getInteger(MarginReconConstant.STAGE_NO);

        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setReconState(ReconResultStatus.SUCCESS.toString());
        stagePlan.setActualAmount(jsonObject.getInteger(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL) +
                jsonObject.getInteger(ClearingReconConstant.ACTUAL_REPAID_INTEREST) +
                jsonObject.getInteger(ClearingReconConstant.ACTUAL_REPAID_PENALTY));
        stagePlan.setIsMargin(true);
        stagePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
        stagePlanService.updatePlanByOrderNoAndStageNo(stagePlan, order.getStageOrderNo(), stageNo);

        clearingRepayReconAgentAdapter.handleMargin(jsonObject, ClearingRepayLabelEnum.BUYBACK);

    }

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> jsonObjectList = new ArrayList<>();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();
                String[] strArr = fileLine.split("\\|");
                if (strArr.length > 7 && strArr[0].equals("D") && strArr[1].contains("fmdraNYFBBC")) {
                    // bizSerial截取
                    String bizSerial = strArr[1].substring(strArr[1].indexOf("fmdra") + 5);
                    TransLog transLog = transLogService.selectTransLogBySerialNoWithBLOBs(bizSerial);

                    // 如果为空/不等于回购/去除灵活还款回购对账
                    if (transLog == null || !TransType.BUY_BACK.name().equals(transLog.getTransType())) {
                        log.info("非回购数据无需处理:{}", strArr[1]);
                        continue;
                    }

                    buildBuyBackPlanList(transLog, jsonObjectList);

                }
            }
        }
        log.info("南银法巴回购文件总数量:{}", jsonObjectList.size());
        return jsonObjectList;
    }

    private void buildBuyBackPlanList(TransLog log, List<JSONObject> jsonObjectList) {
        List<StagePlan> plans = stagePlanService.getStagePlansByOrderNoAndStageNo(IntStream.range(log.getBeginStage(), log.getEndStage() + 1)
                .boxed().collect(toList()), log.getStageOrderNo());
        RepayResult repayResult = JSONObject.parseObject(log.getRespInfo(), RepayResult.class);

        Map<String, String> repayExts = repayResult.getRepayExts();

        plans.forEach(plan -> {
            JSONObject buyBackJson = new JSONObject();
            buyBackJson.put(MarginReconConstant.LOAN_NO, plan.getLoanReceiptNo());
            buyBackJson.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(plan.getFundRepaidTime(), DateStyle.YYYYMMDD));
            buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);
            buyBackJson.put(MarginReconConstant.STAGE_NO, plan.getStageNo());
            buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, plan.getPrincipal());
            if (log.getBeginStage().equals(plan.getStageNo())) {
                buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, new BigDecimal(repayExts.get("FEE")).intValue());
                buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, new BigDecimal(repayExts.get("INTEREST")).intValue());
            } else {
                buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, 0);
                buyBackJson.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, 0);

            }
            jsonObjectList.add(buyBackJson);
        });

    }
}
