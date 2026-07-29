package cn.caijiajia.fundcore;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.bo.income.HxbIncomeNotify;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author wangjingyuan
 * @Date 2020/7/30 4:15 下午
 * @Version 1.0
 **/
public abstract class MockDataBuilder {

    /**
     * mock TransLog
     *
     * @return
     */
    public static TransLog mockTransLog() {
        TransLog transLog = new TransLog();
        transLog.setTransSerial("02564250-d293-4da8-a633-88c6e969fb6e");
        transLog.setBizSerial("2c40057d-b7d6-4dd8-8d3d-ec114f9e8f5f");
        transLog.setTransType("INCOME");
        transLog.setStageOrderNo("CH20200216045723");
        transLog.setBeginStage(4);
        transLog.setEndStage(4);
        transLog.setResult("SUCCESS");
        transLog.setRespInfo("{\"bank\":\"FUQIHXB\",\"bankAmount\":8776,\"bizSerial\":\"2c40057d-b7d6-4dd8-8d3d-ec114f9e8f5f\",\"cardBank\":\"农业银行\",\"cardNo\":\"6228481178970654177\",\"deductChannel\":\"BAOFOOPAY\",\"ext\":\"{\\\"merchantSettleSign\\\":\\\"FUQIHXB\\\",\\\"payFinishTime\\\":\\\"2020-07-21 18:42:14\\\"}\",\"notifyPlans\":[{\"fee\":479,\"interest\":288,\"lateFee\":0,\"leftAmount\":0,\"principle\":8201,\"realRepayAmount\":10208,\"stageNo\":4,\"stageOrderNo\":\"CH202002160457231203\",\"totalAmount\":10208,\"warrantyFee\":1240}],\"repaymentDate\":1595328133000,\"shuheAmount\":1432,\"stageOrderNo\":\"CH20200216045723\",\"thidPartSerial\":\"bf202007210000000000409796\",\"uid\":\"7d5fb72a-b6e5-43c9-8321-b1cc5b3ed447\"}");
        transLog.setUid("7d5fb72a-b6e5-43c9-8321-b1cc5b3ed447");
        transLog.setAmount(10208);
        transLog.setReconState("UNRECON");
        transLog.setBank("FUQIHXB");
        transLog.setDeductChannel("BAOFOOPAY");
        transLog.setCreatedAt(DateUtils.stringToDate("2020-07-21 18:42:15", DateStyle.YYYY_MM_DD_HH_MM_SS));
        transLog.setUpdatedAt(DateUtils.stringToDate("2020-07-21 18:42:15", DateStyle.YYYY_MM_DD_HH_MM_SS));
        return transLog;
    }

    /**
     * mock stagePlan
     *
     * @return
     */
    public static StagePlan mockStagePlan() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(98761);
        stagePlan.setOrderId(15381);
        stagePlan.setStageOrderNo("CH20200216045723");
        stagePlan.setStagePlanNo("CH202002160457231203");
        stagePlan.setStageNo(4);
        stagePlan.setTotalStage(12);
        stagePlan.setRepayDate(DateUtils.stringToDate("2020-06-16 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setPrincipal(8201);
        stagePlan.setInterest(479);
        stagePlan.setTotalAmount(8801);
        stagePlan.setHbStatus("PAY_OFF");
        stagePlan.setHbRepaidTime(DateUtils.stringToDate("2020-07-21 18:42:15", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setFundStatus("LENDING");
        stagePlan.setCreatedAt(DateUtils.stringToDate("2020-02-16 19:18:12", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setUpdatedAt(DateUtils.stringToDate("2020-07-30 08:00:09", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setBizSerial("3c76d344-b5c7-4ec6-8cde-04fab021a4f4");
        stagePlan.setReconState("UNRECON");
        stagePlan.setLoanReceiptNo("20297000019068968");
        stagePlan.setExtraParam("{\"bankAmount\":87.76,\"shuheAmount\":14.32}");
        stagePlan.setDamageFee(121);
        return stagePlan;
    }

    /**
     * mock stagePlan
     *
     * @return
     */
    public static StagePlan mockNextStagePlan() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(98762);
        stagePlan.setOrderId(15381);
        stagePlan.setStageOrderNo("CH20200216045723");
        stagePlan.setStagePlanNo("CH202002160457231204");
        stagePlan.setStageNo(5);
        stagePlan.setTotalStage(12);
        stagePlan.setRepayDate(DateUtils.stringToDate("2020-07-16 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setPrincipal(8252);
        stagePlan.setInterest(428);
        stagePlan.setTotalStage(8719);
        stagePlan.setHbStatus("PAY_OFF");
        stagePlan.setHbRepaidTime(DateUtils.stringToDate("2020-07-30 14:20:03", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setFundStatus("LENDING");
        stagePlan.setCreatedAt(DateUtils.stringToDate("2020-02-16 19:18:12", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setUpdatedAt(DateUtils.stringToDate("2020-07-30 14:20:02", DateStyle.YYYY_MM_DD_HH_MM_SS));
        stagePlan.setBizSerial("3c76d344-b5c7-4ec6-8cde-04fab021a4f4");
        stagePlan.setReconState("UNRECON");
        stagePlan.setLoanReceiptNo("20297000019068968");
        stagePlan.setExtraParam(null);
        stagePlan.setDamageFee(39);
        return stagePlan;
    }


    public static StageOrder mockStageOrder() {
        StageOrder order = new StageOrder();
        order.setId(15381);
        order.setStageOrderNo("CH20200216045723");
        order.setLoanReceiptNo("20297000019068968");
        order.setAmount(100000);
        order.setTotalStage(12);
        order.setInterestRate(new BigDecimal("33.471929"));
        order.setUid("7d5fb72a-b6e5-43c9-8321-b1cc5b3ed447");
        order.setAccountNo("016570660904");
        order.setHbStatus("LENDING");
        order.setFundStatus("LENDING");
        order.setTransSerial("CJ0000282020021619061200265959");
        order.setBizDate(DateUtils.stringToDate("2020-02-16 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS));
        order.setFund("FUQIHXB");
        order.setCreatedAt(DateUtils.stringToDate("2020-02-16 19:00:20", DateStyle.YYYY_MM_DD_HH_MM_SS));
        order.setUpdatedAt(DateUtils.stringToDate("2020-02-16 19:18:11", DateStyle.YYYY_MM_DD_HH_MM_SS));
        return order;
    }


    public static ProcessContext<IncomeNotify> mockContext() {

        // 资方业务流输入项
        IncomeNotify notify = JSONObject.parseObject("{\"bank\":\"FUQIHXB\",\"bankAmount\":8776,\"bizSerial\":\"2c40057d-b7d6-4dd8-8d3d-ec114f9e8f5f\",\"cardBank\":\"农业银行\",\"cardNo\":\"6228481178970654177\",\"deductChannel\":\"BAOFOOPAY\",\"ext\":\"{\\\"merchantSettleSign\\\":\\\"FUQIHXB\\\",\\\"payFinishTime\\\":\\\"2020-07-21 18:42:14\\\"}\",\"notifyPlans\":[{\"fee\":479,\"interest\":288,\"lateFee\":0,\"leftAmount\":0,\"principle\":8201,\"realRepayAmount\":10208,\"stageNo\":4,\"stageOrderNo\":\"CH202002160457231203\",\"totalAmount\":10208,\"warrantyFee\":1240}],\"repaymentDate\":1595328133000,\"shuheAmount\":1432,\"stageOrderNo\":\"CH20200216045723\",\"thidPartSerial\":\"bf202007210000000000409796\",\"uid\":\"7d5fb72a-b6e5-43c9-8321-b1cc5b3ed447\"}",
                IncomeNotify.class);
        HxbIncomeNotify hxbIncomeNotify = new HxbIncomeNotify();
        hxbIncomeNotify.copy(notify);
        ProcessInfo<IncomeNotify> processInfo = ProcessInfo.<IncomeNotify>builder()
                .requestParam(hxbIncomeNotify)
                .build();
        return new InnerProcessContext<>(processInfo);
    }


    public static ProcessContext<HxbIncomeNotify> mockHxbContext() {
        // 资方业务流输入项
        IncomeNotify notify = JSONObject.parseObject("{\"bank\":\"FUQIHXB\",\"bankAmount\":8776,\"bizSerial\":\"2c40057d-b7d6-4dd8-8d3d-ec114f9e8f5f\",\"cardBank\":\"农业银行\",\"cardNo\":\"6228481178970654177\",\"deductChannel\":\"BAOFOOPAY\",\"ext\":\"{\\\"merchantSettleSign\\\":\\\"FUQIHXB\\\",\\\"payFinishTime\\\":\\\"2020-07-21 18:42:14\\\"}\",\"notifyPlans\":[{\"fee\":479,\"interest\":288,\"lateFee\":0,\"leftAmount\":0,\"principle\":8201,\"realRepayAmount\":10208,\"stageNo\":4,\"stageOrderNo\":\"CH202002160457231203\",\"totalAmount\":10208,\"warrantyFee\":1240}],\"repaymentDate\":1595328133000,\"shuheAmount\":1432,\"stageOrderNo\":\"CH20200216045723\",\"thidPartSerial\":\"bf202007210000000000409796\",\"uid\":\"7d5fb72a-b6e5-43c9-8321-b1cc5b3ed447\"}",
                IncomeNotify.class);
        HxbIncomeNotify hxbIncomeNotify = new HxbIncomeNotify();
        hxbIncomeNotify.copy(notify);
        ProcessInfo<HxbIncomeNotify> processInfo = ProcessInfo.<HxbIncomeNotify>builder()
                .requestParam(hxbIncomeNotify)
                .build();
        return new InnerProcessContext<>(processInfo);
    }


    public static class InnerProcessContext<T> implements ProcessContext<T> {

        private Map<String, Object> facts = Maps.newHashMap();

        protected ProcessInfo<T> processInfo;

        public InnerProcessContext(ProcessInfo<T> processInfo) {
            this.processInfo = processInfo;
        }

        @Override
        public boolean isLastTimeExecute() {
            return false;
        }

        @Override
        public boolean isFirstTimeExecute() {
            return false;
        }

        @Override
        public String getBizKey() {
            return null;
        }

        @Override
        public String getBizSerial() {
            return "2c40057d-b7d6-4dd8-8d3d-ec114f9e8f5f";
        }

        @Override
        public T getRequestParam() {
            return getProcessInfo().getRequestParam();
        }

        @Override
        public ProcessInfo<T> getProcessInfo() {
            return processInfo;
        }

        @Override
        public BizFlowTask getBizFlowTask() {
            return null;
        }

        @Override
        public void addFact(String s, Object o) {
            facts.put(s, o);
        }

        @Override
        public void addFacts(Map<String, Object> map) {
            facts.putAll(map);
        }

        @Override
        public Map<String, Object> getFacts() {
            return facts;
        }
    }

}

