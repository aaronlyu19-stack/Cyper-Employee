package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.CalFeeConfigElementObject;
import cn.caijiajia.feecalculator.common.constant.EarlyRepayRuleEnum;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.configs.workshop.AccountBillClientProxy;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

/** 提前还当期相关测试案例
 * @author 1+7
 * @date 2024/2/21 下午2:45
 */
@Ignore
public class BillEarlySingleRepayTest extends BaseTest{

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private RepaySparklingReconTestService repaySparklingReconService;

    public static final String PATH = "early_repay";

    private void configMockByCustomerAndNextStage() {
        CalFeeConfigElementObject calFeeConfigElementObject = new CalFeeConfigElementObject();
        calFeeConfigElementObject.setEarlyRepayRule(EarlyRepayRuleEnum.BY_CUST_IRR.name());
        calFeeConfigElementObject.setStageLeftFeeCalcRule("NEXT_STAGE");
        AccountBillClientProxy mock = Mockito.mock(AccountBillClientProxy.class);
        Mockito.when(mock.getCalFeeConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(calFeeConfigElementObject);
        orderInfoService.setAccountBillClientProxy(mock);
    }

    private void configMockByCustomerAndNotFee() {
        CalFeeConfigElementObject calFeeConfigElementObject = new CalFeeConfigElementObject();
        calFeeConfigElementObject.setEarlyRepayRule(EarlyRepayRuleEnum.BY_CUST_IRR.name());
        calFeeConfigElementObject.setStageLeftFeeCalcRule("NOT_FEE");
        calFeeConfigElementObject.setFundIncomeRechargeScenes("EARLY_REPAY");

        AccountBillClientProxy mock = Mockito.mock(AccountBillClientProxy.class);
        Mockito.when(mock.getCalFeeConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(calFeeConfigElementObject);
        orderInfoService.setAccountBillClientProxy(mock);
    }

    private void configMockByFull() {
        CalFeeConfigElementObject calFeeConfigElementObject = new CalFeeConfigElementObject();
        calFeeConfigElementObject.setEarlyRepayRule(EarlyRepayRuleEnum.BY_FULL.name());
        AccountBillClientProxy mock = Mockito.mock(AccountBillClientProxy.class);
        Mockito.when(mock.getCalFeeConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(calFeeConfigElementObject);
        orderInfoService.setAccountBillClientProxy(mock);
    }

    /**
     * 账单mock - bizflow流程
     * @param file
     * @return
     */
    protected TNTStmtQueryRespFeign mockTNTStmtQuery(String file) {
        TNTStmtQueryRespFeign data = loadTestObj(PATH, file, TNTStmtQueryRespFeign.class);
        StmtQueryClient mock = Mockito.mock(StmtQueryClient.class);
        Mockito.when(mock.tntStmtQueryGroup(Mockito.any())).thenReturn(data);
        orderInfoService.setStmtQueryClient(mock);
        return data;
    }

    /**
     * tnqBill接口，替换tnqContract
     *
     * @param file
     * @return
     */
    protected TnqBillRespFeignV2 mockTnqBill(String file) {
        TnqBillRespFeignV2 billData = loadTestObj(PATH, file, TnqBillRespFeignV2.class);
        TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
        Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
        orderInfoService.setTnqBillClientV2(mockBill);
        return billData;
    }

    private void validateResult(BillRepaymentTrialResp result, String fileName) {
        BillRepaymentTrialResp expect = loadTestObj(PATH, fileName, BillRepaymentTrialResp.class);
        repaySparklingReconService.validBillBizFlowResp(result,expect);
    }

    /**
     * ~~【废弃】资方回灌-剩余息费不收取-首期资方回灌利息过小，兜底后保费不变，回灌后本息和小于回灌前~~
     */
//    @Test
//    public void early_repay_001_normal_sync() {
//        String key = "early_repay_001_normal_sync";
//        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
//        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
//        mockTnqBill("early_repay_001_normal_sync_bill.json");
//        configMockByCustomerAndNotFee();
//        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
//        validateResult(resp, key + "_resp.json");
//    }
    /**
     * 资方回灌-剩余息费不收取-首期资方回灌利息过小，保费不在兜底不变，回灌后总金额等于于回灌前
     */
    @Test
    public void early_repay_011_normal_sync() {
        String key = "early_repay_001_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
        mockTnqBill("early_repay_001_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "early_repay_011_normal_sync_resp.json");
    }

    /**
     * 资方回灌-剩余息费不收取-常规，利息、保费调减
     */
    @Test
    public void early_repay_002_normal_sync() {
        String key = "early_repay_002_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
        mockTnqBill("early_repay_001_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 资方回灌-剩余息费不收取-首期回灌利息过大，保费被调减至0
     */
    @Test
    public void early_repay_003_normal_sync() {
        String key = "early_repay_003_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
        mockTnqBill("early_repay_001_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 资方回灌-剩余息费不收取-第二期回灌利息过大，需调增金额小于第二个保费剩余应还，兜底后第二期利息会小于资方
     */
    @Test
    public void early_repay_004_normal_sync() {
        String key = "early_repay_004_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
        mockTnqBill("early_repay_001_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 非回灌(有hold账标识)
     */
    @Test
    public void early_repay_005_normal_sync() {
        String key = "early_repay_005_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_001_normal_sync_stmt.json");
        mockTnqBill("early_repay_001_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 非回灌(有hold账标识)，多订单多扣款单，第一个扣款单金额>第一个订单金额，按订单按日计息，下一期不收取
     */
    @Test
    public void early_repay_006_normal_sync() {
        String key = "early_repay_006_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_002_normal_sync_stmt.json");
        mockTnqBill("early_repay_002_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 非回灌(有hold账标识)，多订单多扣款单，第一个扣款单金额>第一个订单金额，全收
     */
    @Test
    public void early_repay_007_normal_sync() {
        String key = "early_repay_007_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_002_normal_sync_stmt.json");
        mockTnqBill("early_repay_002_normal_sync_bill.json");
        configMockByCustomerAndNotFee();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 多订单多扣款单，第一个扣款单金额<第一个订单金额，按日计息
     * 期望：每个订单的当期(还款)和未来期(调整)，均放在一个扣款单中
     * 之前问题：
     *      - 订单1分期1、订单1分期2、订单2分期2 放在第一个扣款单中；
     *      - 订单1分期1剩余部分、订单2分期1 放在第二个扣款单中；
     *  此时第一个扣款单入账处理订单2时，订单维度实际入账金额为0（只有调整金额），loancore校验报错
     */
    @Test
    public void early_repay_008_normal_sync() {
        String key = "early_repay_008_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_003_normal_sync_stmt.json");
        mockTnqBill("early_repay_003_normal_sync_bill.json");
        configMockByCustomerAndNextStage();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }

    /**
     * 场景同案例8，验证入参repayDate是否处理时分秒情况
     */
    @Test
    public void early_repay_009_normal_sync() {
        String key = "early_repay_009_normal_sync";
        BillRepaymentTrialReq req = loadTestObj(PATH, key + "_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("early_repay_003_normal_sync_stmt.json");
        mockTnqBill("early_repay_003_normal_sync_bill.json");
        configMockByCustomerAndNextStage();
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, key + "_resp.json");
    }
}
