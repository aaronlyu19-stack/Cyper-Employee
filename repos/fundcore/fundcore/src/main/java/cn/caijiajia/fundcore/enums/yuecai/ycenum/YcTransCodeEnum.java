package cn.caijiajia.fundcore.enums.yuecai.ycenum;

import cn.caijiajia.fundcore.bo.ycbo.response.*;

/**
 * 粤财请求枚举类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 11:21
 * @Version 1.0
 **/
public enum YcTransCodeEnum {

    TRUST_PLAN("信托计划", "/openapi/tcms/queryTrustPlan", TrustPlanResponse.class, "trustPlan"),
    LEND_TRIAL("借款试算", "/openapi/tcms/caluRepayPlan", TrialStageOrderResponse.class, "lendTrial"),
    CREDIT_APPLY("授信申请", "/openapi/tcms/applyCredit/mode2", CreditApplyResponse.class, "creditApply"),
    CREDIT_QUERY("授信结果查询", "/openapi/tcms/queryCreditResult", CreditQueryResponse.class, "creditQuery"),
    QUOTA_HANDLE("额度支用", "/openapi/tcms/useCredit/mode2", QuotaHandleResponse.class, "quotaHandle"),
    LEND_QUERY("放款结果查询", "/openapi/tcms/queryLoanResult", LendQueryResponse.class, "lendQuery"),
    INSURANCE_POLICY_NM("保单号同步", "/openapi/tcms/syncPolicyNo", InsurancePolicyNmSyncResponse.class, "insurancePolicyNm"),
    REPAY_PLAN_QUERY("还款计划查询", "/openapi/tcms/queryRepayPlan", RepayPlanQueryResponse.class, "repayPlanQuery"),
    CREDIT_REPAY("还款", "/openapi/tcms/repay", RepayResponse.class, "Repay"),
    ALL_REPAY("提前全部还款", "/openapi/tcms/prepay", RepayResponse.class, "prepay"),
    REPAY_QUERY("还款结果查询", "/openapi/tcms/repayQuery", RepayQueryResponse.class, "repayQuery"),
    BUY_BACK("回购","openapi/tcms/buyBack",BuyBackResponse.class,"buyBack");

    YcTransCodeEnum(String serviceName, String servicePath, Class responseClass, String obtainDataTemp) {
        this.serviceName = serviceName;
        this.servicePath = servicePath;
        this.responseClass = responseClass;
        this.obtainDataTemp = obtainDataTemp;
    }

    private String serviceName;
    private String servicePath;
    private Class responseClass;
    /**
     * 提数模板
     */
    private String obtainDataTemp;

    public String getServiceName() {
        return serviceName;
    }

    public String getServicePath() {
        return servicePath;
    }

    public Class getResponseClass() {
        return responseClass;
    }

    public String getObtainDataTemp() {
        return obtainDataTemp;
    }
}
