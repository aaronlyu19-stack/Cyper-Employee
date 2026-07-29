package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * 还款计划文件处理抽象类
 *
 * @Author wangjingyuan
 * @Date 2020/5/27 6:55 下午
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractPlanAnalysisService implements IAnalysisProcessService {

    private static final String JSON_KEY_ORDER_NO = "orderNo";
    private static final String JSON_KEY_PLAN_LIST = "list";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageService stageService;

    /**
     * 处理数据
     *
     * @param jsonObject
     */
    @Override
    public void process(JSONObject jsonObject) {
        String orderNo = jsonObject.getString(JSON_KEY_ORDER_NO);
        List<PlanInfo> list = jsonObject.getJSONArray(JSON_KEY_PLAN_LIST).toJavaList(PlanInfo.class);
        List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        if (CollectionUtils.isEmpty(stagePlanByStageOrderNo)) {
            insertPlan(list, orderNo);
        } else {
            updatePlan(list, orderNo);
        }
    }

    /**
     * 更新还款计划
     *
     * @param list
     * @param orderNo
     */
    protected void updatePlan(List<PlanInfo> list, String orderNo) {
        list.forEach(plan -> {
            if (!plan.hasPayoff) {
                StagePlan stagePlan = new StagePlan();
                stagePlan.setDamageFee(plan.damageFee);
                stagePlan.setPrincipal(plan.principal == 0 ? null : plan.principal);
                stagePlan.setInterest(plan.interest == 0 ? null : plan.interest);
                Integer totalAmount = plan.principal + plan.interest;
                stagePlan.setTotalAmount(totalAmount == 0 ? null : totalAmount);
                stagePlanService.updatePlanByOrderNoAndStageNo(stagePlan, orderNo, plan.stageNo);
            }
        });
    }

    /**
     * 批量插入还款计划
     *
     * @param list
     * @param orderNo
     */
    protected void insertPlan(List<PlanInfo> list, String orderNo) {
        List<StagePlan> collect = list.stream().map(plan -> {
            StagePlan repayPlan = new StagePlan();
            repayPlan.setStageNo(plan.stageNo);
            repayPlan.setStageOrderNo(orderNo);
            repayPlan.setTotalStage(list.size());
            repayPlan.setRepayDate(plan.repayDate);
            repayPlan.setPrincipal(plan.principal);
            repayPlan.setInterest(plan.interest);
            repayPlan.setTotalAmount(plan.principal + plan.interest);
            repayPlan.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            repayPlan.setLoanReceiptNo(plan.loanReceiptNo);
            repayPlan.setDamageFee(plan.damageFee);
            repayPlan.setAssetId(plan.getAssetId());
            return repayPlan;
        }).collect(Collectors.toList());
        stageService.batchInsertStagePlan(collect);
    }


    /**
     * 解析文件内容
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        Map<String, JSONObject> fileMap = Maps.newHashMap();
        try {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    //如果有一行
                    String s = scanner.nextLine();
                    if (StringUtils.isBlank(s)) {
                        continue;
                    }
                    // 将字符串转换为还款计划内容
                    PlanInfo planInfo = convertToPlan(s);
                    String orderNo = planInfo.getOrderNo();
                    // 添加到还款计划列表中
                    JSONObject jsonObject = fileMap.get(orderNo);
                    if (jsonObject == null) {
                        jsonObject = new JSONObject();
                        jsonObject.put(JSON_KEY_ORDER_NO, orderNo);
                        jsonObject.put(JSON_KEY_PLAN_LIST, new JSONArray(Lists.newArrayList(planInfo)));
                        fileMap.put(orderNo, jsonObject);
                    } else {
                        JSONArray jsonArray = (JSONArray) jsonObject.get(JSON_KEY_PLAN_LIST);
                        jsonArray.add(planInfo);
                    }
                }
            }
            return Lists.newArrayList(fileMap.values());
        } catch (Exception e) {
            log.warn("解析还款计划文件异常", e);
        }
        return null;
    }

    /**
     * 根据资方转换格式
     *
     * @param lineStr
     * @return
     */
    protected abstract PlanInfo convertToPlan(String lineStr);

    /**
     * 还款计划文件内容
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class PlanInfo {
        /**
         * 订单号
         */
        private String orderNo;
        /**
         * 借据号
         */
        private String loanReceiptNo;
        /**
         * 期号
         */
        private Integer stageNo;
        /**
         * 是否结清
         */
        private Boolean hasPayoff;
        /**
         * 本金
         */
        private Integer principal;
        /**
         * 利息
         */
        private Integer interest;
        /**
         * 罚息
         */
        private Integer damageFee;
        /**
         * 还款日
         */
        private Date repayDate;
        /**
         * 还款类型
         * 1.当期结清  2.逾期  4.提前结清 9.未到期
         */
        private String repayType;

        private String assetId;
    }
}
