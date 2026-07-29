package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.ygxjcfc;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.ClearingLendTransContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingLendSuccessHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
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
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Created by huangshimin on 2021-04-22.
 */
@Service(value = "ygxjcfcPlanAnalysisService")
@Slf4j
public class YgxjcfcPlanAnalysisService implements IAnalysisProcessService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StageService stageService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingLendSuccessHandler clearingLendSuccessHandler;

    private ThreadLocal<Map<String, JSONObject>> jsonObjectThreadLocal = ThreadLocal.withInitial(() -> Maps.<String, JSONObject>newHashMap());


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        Map<String, JSONObject> objectMap = jsonObjectThreadLocal.get();

        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();

                List<String> item = Splitter.on("|+|").splitToList(fileLine);
                String applyNo = item.get(1);
                StageOrder order = stageOrderService.getStageOrderByTransSerial(applyNo);
                if (order == null || StringUtils.isBlank(fileLine)) throw new CjjServerException(1001, "查询不到对应订单 文件内容=" + fileLine);

                RepayPlanStoreResult.RepayPlan repayPlan = covertRepayPlan(item);
                JSONArray fundPlan;
                if (objectMap.containsKey(applyNo)) {
                    // 如果之前已经存在同一笔订单的分期，就直接添加
                    fundPlan = objectMap.get(applyNo).getJSONArray("list");
                } else {
                    // 不存在则重新添加
                    fundPlan = new JSONArray();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("transSerial", applyNo);
                    jsonObject.put("list", fundPlan);
                    objectMap.put(applyNo, jsonObject);
                }
                fundPlan.add(repayPlan);
            }
        } finally {
            jsonObjectThreadLocal.remove();
        }

        return Lists.newArrayList(objectMap.values());
    }

    private RepayPlanStoreResult.RepayPlan covertRepayPlan(List<String> item) {
        return RepayPlanStoreResult.RepayPlan.builder()
                .stageNo(Integer.valueOf(item.get(3)))
                .repayDate(DateUtils.stringToDate(item.get(6), DateStyle.YYYYMMDD))
                .totalAmount(MoneyUtil.yuan2Fen(new BigDecimal(item.get(10))) + MoneyUtil.yuan2Fen(new BigDecimal(item.get(8))))
                .interest(MoneyUtil.yuan2Fen(new BigDecimal(item.get(10))))
                .principal(MoneyUtil.yuan2Fen(new BigDecimal(item.get(8))))
                .build();
    }

    @Override
    public void process(JSONObject jsonObject) {
        String transSerial = jsonObject.getString("transSerial");
        StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);

        List<RepayPlanStoreResult.RepayPlan> repayPlans = jsonObject.getJSONArray("list").toJavaList(RepayPlanStoreResult.RepayPlan.class);

        List<StagePlan> planList = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        if (planList == null || planList.isEmpty()) {

            stageService.batchInsertStagePlan(stagePlanService.buildStagePlans(repayPlans, order.getStageOrderNo()));

            ClearingLendTransContext lendTransContext = ClearingLendTransContext.builder()
                    .assetPlans(repayPlans)
                    .bank(order.getFund())
                    .stageOrderNo(order.getStageOrderNo())
                    .build();

            clearingLendSuccessHandler.handle(lendTransContext);
        }
    }
}
