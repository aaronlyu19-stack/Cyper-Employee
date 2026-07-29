package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.haiercfc;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 海尔消金助贷代偿及买断文件
 * Created by huangshimin on 2022-01-01.
 */
@Slf4j
@Service
public class HaiercashCompensateAnalysisService implements IAnalysisProcessService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void process(JSONObject jsonObject) {
        String orderNo = jsonObject.getString("orderNo");
        Integer stageNo = jsonObject.getInteger(MarginReconConstant.STAGE_NO);
        Date realCompensateDate = DateUtils.stringToDate(jsonObject.getString(MarginReconConstant.MARGIN_DATE), DateStyle.YYYY_MM_DD);
        String operType = jsonObject.getString("operType");

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundRepaidTime(realCompensateDate);
        stagePlan.setReconState(ReconResultStatus.SUCCESS.toString());
        stagePlan.setActualAmount(jsonObject.getInteger("realCompensateAmt"));
        stagePlan.setIsMargin(true);
        stagePlan.setFundPreStatus("H".equals(operType) ? BuybackTagEnum.BUYBACK.name() : null);
        stagePlanService.updatePlanByOrderNoAndStageNo(stagePlan, orderNo, stageNo);

        if (jsonObject.getBoolean("settle")) {
            StageOrder order = new StageOrder();
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            order.setFundRepayTime(realCompensateDate);
            stageOrderService.updateOrderByOrderNo(order, orderNo);
        }

        clearingRepayReconAgentAdapter.handleMargin(jsonObject, "H".equals(operType) ? ClearingRepayLabelEnum.BUYBACK : ClearingRepayLabelEnum.COMPENSATORY);

    }

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> jsonObjectList = new ArrayList<>();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();


                List<String> item = Splitter.on("<#>").splitToList(fileLine);


                StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(item.get(1));
                if (order == null || StringUtils.isBlank(fileLine)) {
                    log.warn("海尔消金代偿文件解析异常:{}", fileStr);
                    continue;
                }

                List<String> stageNoStrList = Splitter.on(",").splitToList(item.get(7));
                if (stageNoStrList.size() > 1) {
                    List<Integer> stageNoList = Lists.newArrayList();
                    stageNoStrList.forEach(str -> stageNoList.add(Integer.valueOf(str)));

                    List<StagePlan> planList = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, order.getStageOrderNo());
                    for (int i = planList.size() - 1; i >= 0; i--) {
                        StagePlan plan = planList.get(i);
                        // 总的利息
                        Integer integer = MoneyUtil.yuan2Fen(item.get(8)) - MoneyUtil.yuan2Fen(item.get(9));
                        JSONObject marginFile = buildStageObject(plan.getStageNo(), i == 0 ? plan.getPrincipal() + integer : plan.getPrincipal(),
                                plan.getPrincipal(), i == 0 ? integer : 0, 0, 0);
                        marginFile.put("orderNo", order.getStageOrderNo());
                        marginFile.put(MarginReconConstant.MARGIN_DATE, item.get(5));
                        marginFile.put("operType", item.get(13));
                        marginFile.put("settle", order.getTotalStage().equals(Collections.max(stageNoList)));
                        marginFile.put(MarginReconConstant.LOAN_NO, item.get(1));
                        jsonObjectList.add(marginFile);
                    }

                } else {
                    JSONObject marginFile = buildStageObject(Integer.valueOf(stageNoStrList.get(0)), MoneyUtil.yuan2Fen(item.get(8)),
                            MoneyUtil.yuan2Fen(item.get(9)), MoneyUtil.yuan2Fen(item.get(10)), MoneyUtil.yuan2Fen(item.get(11)), MoneyUtil.yuan2Fen(item.get(12)));
                    marginFile.put("orderNo", order.getStageOrderNo());
                    marginFile.put(MarginReconConstant.MARGIN_DATE, item.get(5));
                    marginFile.put("operType", item.get(13));
                    marginFile.put("settle", order.getTotalStage().equals(Integer.valueOf(item.get(7))));
                    marginFile.put(MarginReconConstant.LOAN_NO, item.get(1));
                    jsonObjectList.add(marginFile);
                }
            }
        }
        return jsonObjectList;
    }

    private JSONObject buildStageObject(Integer stageNo, Integer realCompensateAmt,
                                        Integer actualRepaidPrincipal, Integer actualRepaidInterest,
                                        Integer actualRepaidPenalty, Integer actualRepaidFee) {
        JSONObject marginFile = new JSONObject();
        marginFile.put(MarginReconConstant.STAGE_NO, stageNo);
        marginFile.put("realCompensateAmt", realCompensateAmt);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, actualRepaidPrincipal);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, actualRepaidInterest);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, actualRepaidPenalty);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, actualRepaidFee);

        return marginFile;
    }
}
