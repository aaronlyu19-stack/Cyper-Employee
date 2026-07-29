package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.byxj;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by huangshimin on 2022-04-28.
 */
@Slf4j
@Service
public class ByxjCompensateAnalysisService implements IAnalysisProcessService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void process(JSONObject jsonObject) {
        String orderNo = jsonObject.getString(MarginReconConstant.ORDER_NO);
        Integer stageNo = jsonObject.getInteger(MarginReconConstant.STAGE_NO);
        Date realCompensateDate = DateUtils.stringToDate(jsonObject.getString(MarginReconConstant.MARGIN_DATE), DateStyle.YYYYMMDD);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundRepaidTime(realCompensateDate);
        stagePlan.setReconState(ReconResultStatus.SUCCESS.toString());
        stagePlan.setActualAmount(jsonObject.getInteger(MarginReconConstant.MARGIN_AMT));
        stagePlan.setIsMargin(true);
        stagePlanService.updatePlanByOrderNoAndStageNo(stagePlan, orderNo, stageNo);

        if (jsonObject.getBoolean(MarginReconConstant.IS_LAST_STAGE)) {
            StageOrder order = new StageOrder();
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            order.setFundRepayTime(realCompensateDate);
            stageOrderService.updateOrderByOrderNo(order, orderNo);
        }

        clearingRepayReconAgentAdapter.handleMargin(jsonObject, ClearingRepayLabelEnum.COMPENSATORY);

    }

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> jsonObjectList = new ArrayList<>();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();

                String[] strArr = fileLine.split("\\|");

                StageOrder order = stageOrderService.getStageOrderByTransSerial(strArr[1]);
                if (order == null || StringUtils.isBlank(fileLine)) {
                    log.warn("北银消金代偿文件解析异常:{}", fileLine);
                    continue;
                }

                JSONObject marginFile = new JSONObject();
                marginFile.put(MarginReconConstant.STAGE_NO, strArr[2]);
                marginFile.put(MarginReconConstant.MARGIN_AMT, strArr[5]);
                marginFile.put(MarginReconConstant.MARGIN_DATE, strArr[4]);
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, strArr[6]);
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, strArr[7]);
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, strArr[8]);
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);
                marginFile.put(MarginReconConstant.LOAN_NO, order.getLoanReceiptNo());
                marginFile.put(MarginReconConstant.ORDER_NO, order.getStageOrderNo());
                marginFile.put(MarginReconConstant.IS_LAST_STAGE, Objects.equals(order.getTotalStage(), Integer.valueOf(strArr[2])));

                jsonObjectList.add(marginFile);

            }
        }
        return jsonObjectList;
    }
}

