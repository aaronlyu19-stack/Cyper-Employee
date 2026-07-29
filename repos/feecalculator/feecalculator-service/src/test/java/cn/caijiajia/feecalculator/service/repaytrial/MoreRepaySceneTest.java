package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.CalFeeConfigElementObject;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.constant.EarlyRepayRuleEnum;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.configs.workshop.AccountBillClientProxy;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.feecalculator.service.v4.stmt.StmtRepayProcess20000BaseInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.eq;

/**
 * desc: 多还款模式打包还款
 *
 * @author 1+7
 * @date 2024/5/14 6:41 PM
 */
@Ignore
public class MoreRepaySceneTest extends BaseTest{

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private StmtRepayProcess20000BaseInfo stmtRepayProcess20000BaseInfo;
    @Autowired
    private RepaySparklingReconTestService repaySparklingReconService;

    public static final String PATH = "more_repay_scene";

    /**
     * 提前还当期按日计息、剩余息费不收取、
     */
    private void configMockByCustomerAndNotFee() {
        AccountBillClientProxy mock = Mockito.mock(AccountBillClientProxy.class);

        CalFeeConfigElementObject highestIrr = new CalFeeConfigElementObject();
        highestIrr.setEarlyRepayRule(EarlyRepayRuleEnum.BY_HIGHEST_IRR.name());
        highestIrr.setStageLeftFeeCalcRule("NEXT_STAGE");
        Mockito.when(mock.getCalFeeConfig(eq("FOCUS_LOAN"), Mockito.any(), Mockito.any())).thenReturn(highestIrr);

        CalFeeConfigElementObject customerIrr = new CalFeeConfigElementObject();
        customerIrr.setEarlyRepayRule(EarlyRepayRuleEnum.BY_CUST_IRR.name());
        customerIrr.setStageLeftFeeCalcRule("NOT_FEE");
        customerIrr.setFundIncomeRechargeScenes("EARLY_REPAY");
        Mockito.when(mock.getCalFeeConfig(eq("AIBANKDCP_ZSPH"), Mockito.any(), Mockito.any())).thenReturn(customerIrr);

        CalFeeConfigElementObject full = new CalFeeConfigElementObject();
        full.setEarlyRepayRule(EarlyRepayRuleEnum.BY_FULL.name());
        Mockito.when(mock.getCalFeeConfig(eq("FOCUS_LOAN_ZHX"), Mockito.any(), Mockito.any())).thenReturn(full);
        orderInfoService.setAccountBillClientProxy(mock);
    }


    /**
     * 账单mock - bizflow流程
     *
     * @param clsLoans
     * @return
     */
    private void mockQueryClsLoanMapAndStmtByBillNos(String clsLoans, String stmt) {
        Map<String,JSONObject> data = loadTestObj(PATH, clsLoans, Map.class);
        Map<String, LoanInfoNewItemFeignV2> dataFormat = data.entrySet().stream().collect(
                Collectors.toMap(Map.Entry::getKey, entry -> JSONObject.parseObject(entry.getValue().toString(), LoanInfoNewItemFeignV2.class), (v1, v2) -> v1)
        );
        LoanCoreProxy mock = Mockito.mock(LoanCoreProxy.class);
        Mockito.when(mock.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(dataFormat);
        TNTStmtQueryRespFeign dataTNTStmtQueryRespFeign = loadTestObj(PATH, stmt, TNTStmtQueryRespFeign.class);
        Mockito.when(mock.getStmtQueryRespFeign(Mockito.any(), Mockito.any())).thenReturn(dataTNTStmtQueryRespFeign);
        orderInfoService.setLoanCoreProxy(mock);
        stmtRepayProcess20000BaseInfo.setLoanCoreProxy(mock);
    }


    /**
     * 账单mock - bizflow流程
     *
     * @param clsLoans
     * @return
     */
    private void mockQueryClsLoanMapByBillNos(String clsLoans) {
        Map<String,JSONObject> data = loadTestObj(PATH, clsLoans, Map.class);
        Map<String, LoanInfoNewItemFeignV2> dataFormat = data.entrySet().stream().collect(
                Collectors.toMap(Map.Entry::getKey, entry -> JSONObject.parseObject(entry.getValue().toString(), LoanInfoNewItemFeignV2.class), (v1, v2) -> v1)
        );
        LoanCoreProxy mock = Mockito.mock(LoanCoreProxy.class);
        Mockito.when(mock.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(dataFormat);
        orderInfoService.setLoanCoreProxy(mock);
        stmtRepayProcess20000BaseInfo.setLoanCoreProxy(mock);
    }


    private void mockBankStageOrder(String bankStageOrder) {
        BankStageOrderBo data = loadTestObj(PATH, bankStageOrder, BankStageOrderBo.class);

        BankGatewayProxyService mock = Mockito.mock(BankGatewayProxyService.class);
        Mockito.when(mock.getStageOrder(Mockito.any())).thenReturn(data);
        orderInfoService.setBankGatewayProxyService(mock);
    }

    private void validateOrderResult(RepaymentTrialRespV3 result, String fileName) {
        RepaymentTrialRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialRespV3.class);
        try {
            repaySparklingReconService.validBizFlowResp(expect, result);
        } catch (Exception e) {
            System.out.println("结果：" + JSONObject.toJSONString(result) + "\n期望：" + JSONObject.toJSONString(expect));
            throw e;
        }
    }

    private void validateResult(BillRepaymentTrialResp result, String fileName) {
        BillRepaymentTrialResp expect = loadTestObj(PATH, fileName, BillRepaymentTrialResp.class);
        repaySparklingReconService.validBillBizFlowResp(result, expect);
    }

    /**
     * 6期订单还前3期，逾期 + 提前还当期 + 提前还未来期
     * 三个订单提前还当期分别：全收、按日计息、按挡板计息
     *
     */
    @Test
    public void more_repay_scene_001_normal() {
        String key = "more_repay_scene_001_normal";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockQueryClsLoanMapAndStmtByBillNos("more_repay_scene_001_normal_cls_loans.json", "more_repay_scene_001_normal_stmt.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 6期订单还前3期，逾期 + 提前还当期，还款优惠券+溢缴款
     * 三个订单提前还当期分别：全收、按日计息、按挡板计息
     *
     */
    @Test
    public void more_repay_scene_002_normal() {
        String key = "more_repay_scene_002_normal";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockQueryClsLoanMapAndStmtByBillNos("more_repay_scene_001_normal_cls_loans.json", "more_repay_scene_002_normal_stmt.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 6期订单还前3期，逾期 + 提前结清，还款优惠券+溢缴款
     * 三个订单提前还当期分别：全收、按日计息、按挡板计息
     *
     */
    @Test
    public void more_repay_scene_003_normal() {
        String key = "more_repay_scene_003_normal";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockQueryClsLoanMapAndStmtByBillNos("more_repay_scene_001_normal_cls_loans.json","more_repay_scene_001_normal_stmt.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
//        validateResult(resp, key + "_resp.json");
    }
    /**
     *
     * 6期订单还前3期，提前结清，还款优惠券+溢缴款
     * 三个订单提前还当期分别：全收、按日计息、按挡板计息
     *
     */
    @Test
    public void more_repay_scene_004_normal() {
        String key = "more_repay_scene_004_normal";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockQueryClsLoanMapAndStmtByBillNos("more_repay_scene_001_normal_cls_loans.json","more_repay_scene_001_normal_stmt.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
//        validateResult(resp, key + "_resp.json");
    }

    /**
     * 多优惠券场景，单订单提前结清
     */
    @Test
    public void more_repay_scene_005_normal() {
        String key = "more_repay_scene_005_normal";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockQueryClsLoanMapAndStmtByBillNos("more_repay_scene_005_normal_cls_loans.json","more_repay_scene_005_normal_stmt.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 多优惠券场景，单订单提前结清
     */
    @Test
    public void more_repay_scene_order_001_normal() {
        String key = "more_repay_scene_order_001_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("more_repay_scene_order_001_normal_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 多优惠券场景，单订单提前结清
     */
    @Test
    public void more_repay_scene_order_002_normal() {
        String key = "more_repay_scene_order_002_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("more_repay_scene_order_002_normal_cls_loans.json");
        mockBankStageOrder("more_repay_scene_order_002_normal_bankA_stage_order.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 全回灌资方批扣回灌&多repayScene
     */
    @Test
    public void more_repay_scene_order_003_normal() {
        String key = "more_repay_scene_order_003_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("more_repay_scene_order_003_normal_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 纵向入账不回灌资方本息，直接入账（资方扣资方应收金额场景，非随借随还）
     */
    @Test
    public void more_repay_scene_order_004_normal() {
        String key = "more_repay_scene_order_004_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos(key+"_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 纵向入账不回灌资方本息，直接入账（资方扣资方应收金额场景，随借随还）
     */
    @Test
    public void more_repay_scene_order_005_normal() {
        String key = "more_repay_scene_order_005_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos(key+"_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 纵向入账不回灌资方本息，直接入账（资方扣资方应收金额场景，非随借随还，部分还款）
     */
    @Test
    public void more_repay_scene_order_006_normal() {
        String key = "more_repay_scene_order_006_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos(key+"_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 纵向入账不回灌资方本息，直接入账（资方扣资方应收金额场景，随借随还，部分还款）
     */
    @Test
    public void more_repay_scene_order_007_normal() {
        String key = "more_repay_scene_order_007_normal";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("more_repay_scene_order_006_normal_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }


    /**
     * 逾期后跳期提前结清
     * 共3期，第1期已还，第2期逾期未还，现发起第三期第提前结清试算
     */
    @Test
    public void more_repay_scene_order_008_normal() {
        String key = "jump_stage_earlysettle";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("jump_stage_earlysettle_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，提前还当期，全收
     * 共6期，第1期内提前还款
     */
    @Test
    public void amcLoanEarlyRepay() {
        String key = "amc_early_repay";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_repay_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，提前结清
     * 共6期，第1期内提前结清
     */
    @Test
    public void amcLoanEarlySettle() {
        String key = "amc_early_settle";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，逾期 + 提前结清
     * 共6期，第1期逾期，第二期内发起提前结清
     */
    @Test
    public void amcLoanEarlySettle2() {
        String key = "amc_early_settle_2";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，提前结清，资方扣成功我方扣失败，仍然按提前结清处理，纵向入账，此时资方扣本+息+保金额，我方按自有纵向入账，依次入本、息、提、保、AMC、罚
     * 共6期，第1期内提前结清
     */
    @Test
    public void amcLoanEarlySettle3() {
        String key = "amc_early_settle_3";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，无保费，资方扣资方应收，全部成功
     * 共6期，第1期内提前结清
     */
    @Test
    public void amcLoanEarlySettle4() {
        String key = "amc_early_settle_4";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans_without_warranty.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，无保费，资方扣资方应收，且资方扣成功我方扣失败，纵向入账，资方本息比我方多1分钱，最终入账本、息、提
     * 共6期，第1期内提前结清
     */
    @Test
    public void amcLoanEarlySettle5() {
        String key = "amc_early_settle_5";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans_without_warranty.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * AMC借据，无保费，资方扣资方应收，且资方扣成功我方扣失败，纵向入账，资方扣款金额比我方本息多1分钱(模拟罚息)，最终我方入账本、息、AMC
     * 共6期，第1期逾期还款
     */
    @Test
    public void amcLoanEarlySettle6() {
        String key = "amc_early_settle_6";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("amc_early_settle_cls_loans_without_warranty.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }

    /**
     * 多扣款单，多订单场景，按资方 + 扣款方式 + 还款模式 判断纵向入账
     * 两个订单：订单1提前结清，订单2提前还当期
     * 扣款单：资方扣本息保 ，客账剩余
     */
    @Test
    public void longitudinalIncome01() {
        String key = "longitudinal_income_01";
        RepaymentTrialReqV3 req = loadTestObj(PATH, key + "_req.json", RepaymentTrialReqV3.class);
        mockQueryClsLoanMapByBillNos("longitudinal_income_cls_loan_01.json");
        RepaymentTrialRespV3 resp  = repayTrialBizFlowService.orderRepayTrial(req);
        validateOrderResult(resp, key + "_resp.json");
    }
}
