package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialV3Service;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * <pre>
 *  账单制还款试算测试类
 * </pre>
 * Created by maxinyu on 2021-04-07.
 */
@Deprecated
@Ignore
public class RepaymentTrialBillOldTest extends BaseTest {

    @Autowired
    private RepayTrialV3Service repayTrialV3Service;

    @Autowired
    private OrderService orderService;

    public static final String PATH = "case_bill_data";

    @Test
    public void test_V3(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_0_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_0.json");
        mockTnqContract("contract_0.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        System.out.println(JSON.toJSONString(resp));
        System.out.println("V3");
    }

    private void validateResult(BillRepaymentTrialResp result, String fileName) {
        BillRepaymentTrialResp expect = loadTestObj(PATH, fileName, BillRepaymentTrialResp.class);
        for (int i = 0; i < result.getCouponRepaymentTrialResps().size(); i ++) {
            validateRepaymentTrialRespV3(result.getCouponRepaymentTrialResps().get(i).getRepaymentTrialRespV3(), expect.getCouponRepaymentTrialResps().get(i).getRepaymentTrialRespV3());
        }
    }

    private void validateRepaymentTrialRespV3(RepaymentTrialRespV3 result, RepaymentTrialRespV3 expect) {
        for (RepaymentDetailByDeduct key : expect.getRepaymentDetailByDeducts()) {
            RepaymentDetailByDeduct detailByDeduct = result.getRepaymentDetailByDeducts().stream()
                    .filter(it -> it.getIncomeOrder().equals(key.getIncomeOrder())).findFirst().get();
            validateDeduct(detailByDeduct, key);
        }

        for (Map.Entry<String, RepaymentOrderResult> entry : result.getOrderResultMap().entrySet()) {
            String orderNo = entry.getKey();
            validateOrderResult(result.getOrderResultMap().get(orderNo),expect.getOrderResultMap().get(orderNo));
        }

    }

    private void validateDeduct(RepaymentDetailByDeduct result, RepaymentDetailByDeduct expect) {
        Assert.assertTrue(Objects.equals(result.getIncomeOrder(), expect.getIncomeOrder()));
        Assert.assertTrue(Objects.equals(result.getType(), expect.getType()));
        //Assert.assertTrue(Objects.equals(result.getCouponUseAmount(), expect.getCouponUseAmount()));

        for (IncomeOrderTrialFeign info : result.getRepaymentOrderInfos()) {
            IncomeOrderTrialFeign incomeOrderTrialFeign = expect.getRepaymentOrderInfos().stream().filter(it -> it.getBillNo().equals(info.getBillNo())).findFirst().get();
            validateIncome(info, incomeOrderTrialFeign);
        }
    }

    private void validateIncome(IncomeOrderTrialFeign result, IncomeOrderTrialFeign expect) {
        Integer standRepayAmt = expect.getRepayAmount();
        Integer bizRepayAmt = result.getRepayAmount();
        Assert.assertTrue(Objects.equals(result.getRepayAmount(), expect.getRepayAmount()));
        Assert.assertTrue(Objects.equals(result.getAmount(), expect.getAmount()));
        //Assert.assertTrue(Objects.equals(result.getEarlySettleAmount(), expect.getEarlySettleAmount()));
        Assert.assertTrue(Objects.equals(result.getLeftAmount(), expect.getLeftAmount()));

        for (IncomePlanTrialFeign plan : result.getIncomePlanTrialList()) {
            IncomePlanTrialFeign tmp = expect.getIncomePlanTrialList().stream().filter(it -> it.getTermId().equals(plan.getTermId())).findFirst().get();
            validatePlan(plan, tmp);
        }
    }

    private void validatePlan(IncomePlanTrialFeign result, IncomePlanTrialFeign expect) {
        Assert.assertTrue(Objects.equals(result.getRepayAmount(), expect.getRepayAmount()));
        Assert.assertTrue(Objects.equals(result.getAmount(), expect.getAmount()));
        Assert.assertTrue(Objects.equals(result.getLeftAmount(), expect.getLeftAmount()));

        for (String key : result.getAdjustAmountInfoMap().keySet()) {
            validateCom(result.getAdjustAmountInfoMap().get(key), expect.getAdjustAmountInfoMap().get(key));
        }
    }

    private void validateCom(AdjustAmountInfoBoFeign result, AdjustAmountInfoBoFeign expect) {
        Assert.assertTrue(Objects.equals(result.getPreValue(), expect.getPreValue()));
        Assert.assertTrue(Objects.equals(result.getPreLeftValue(), expect.getPreLeftValue()));
        Assert.assertTrue(Objects.equals(result.getPostValue(), expect.getPostValue()));
        Assert.assertTrue(Objects.equals(result.getPostLeftValue(), expect.getPostLeftValue()));

        Assert.assertTrue(Objects.equals(result.getChangeLeftValue(), expect.getChangeLeftValue()));
        Assert.assertTrue(Objects.equals(result.getChangeValue(), expect.getChangeValue()));
        Assert.assertTrue(Objects.equals(result.getRepayValue(), expect.getRepayValue()));
        Assert.assertTrue(Objects.equals(result.getRepayCouponDownValue(), expect.getRepayCouponDownValue()));
        Assert.assertTrue(Objects.equals(result.getRepayCouponReverseValue(), expect.getRepayCouponReverseValue()));

        Assert.assertTrue(Objects.equals(result.getReduceValue(), expect.getReduceValue()));
    }

    private void validateOrderResult(RepaymentOrderResult result, RepaymentOrderResult expect) {
        Assert.assertTrue(Objects.equals(result.getRepayAmount(), expect.getRepayAmount()));
        Assert.assertTrue(Objects.equals(result.getCouponReduceValue(), expect.getCouponReduceValue()));
        Assert.assertTrue(Objects.equals(result.getEarlySettleType(), expect.getEarlySettleType()));

        result.getRepaymentPlanResults().forEach(it -> {
            RepaymentPlanResult repaymentPlanResult = expect.getRepaymentPlanResults().stream().filter(other -> it.getStagePlanNo().equals(other.getStagePlanNo()))
                    .findFirst().get();
            validatePlanResult(it, repaymentPlanResult);
        });
    }

    private void validatePlanResult(RepaymentPlanResult result, RepaymentPlanResult expect) {
        Assert.assertTrue(Objects.equals(result.getRepayAmount(), expect.getRepayAmount()));
        Assert.assertTrue(Objects.equals(result.getAmount(), expect.getAmount()));
        Assert.assertTrue(Objects.equals(result.getPlanStatus(), expect.getPlanStatus()));
        Assert.assertTrue(Objects.equals(result.getLeftAmount(), expect.getLeftAmount()));

    }


    /**
     * 账单mock - v3流程
     * @param file
     * @return
     */
    protected TNTStmtQueryRespFeign mockTNTStmtQuery(String file) {
        TNTStmtQueryRespFeign data = loadTestObj(PATH, file, TNTStmtQueryRespFeign.class);
        StmtQueryClient mock = Mockito.mock(StmtQueryClient.class);
        Mockito.when(mock.tntStmtQueryGroup(Mockito.any())).thenReturn(data);
        orderService.setStmtQueryClient(mock);
        return data;
    }

    /**
     * 订单mock - v3流程
     * @param file
     * @return
     */
    protected TNQContractRespFeign mockTnqContract(String file) {
        TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
        ContractClient mock = Mockito.mock(ContractClient.class);
        Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
        orderService.setContractClient(mock);
        return data;
    }







/*******************V3原逻辑校验*****************************************************************************************/

    /**
     * 单订单 - 直减券，提前结清场景(byAmount)
     */
    @Test
    public void testV3_1(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_1_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_1.json");
        mockTnqContract("contract_1.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_v3_1_res.json");
    }

    /**
     * 单订单 - 直减券，提前结清场景(byOrder)
     */
    @Test
    public void testV3_rpy(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_rpy_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_rpy.json");
        mockTnqContract("contract_rpy.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_v3_rpy_res.json");
    }

    /**
     * 单订单 - 溢缴款，提前结清场景
     */
    @Test
    public void testV3_2(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_2_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_2.json");
        mockTnqContract("contract_2.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_v3_2_res.json");
    }

    /**多订单*****/

    /**
     * 多订单 - 无优惠券，正常还款场景
     */
    @Test
    public void testV3_sgl_ded_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor.json");
        mockTnqContract("contract_sgl_nor.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_res.json");
    }

    /**
     * 多订单 - 直减券，正常还款场景
     */
    @Test
    public void testV3_sgl_ded_sub_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_sub.json");
        mockTnqContract("contract_sgl_nor_sub.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_sub_res.json");
    }

    /**
     * 多订单 - 折扣券，正常还款场景
     */
    @Test
    public void testV3_sgl_ded_dsc_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_dsc.json");
        mockTnqContract("contract_sgl_nor_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_dsc_res.json");
    }

    /**
     * 多订单 - 直减券，IRR, 提前结清场景
     */
    @Test
    public void testV3_sgl_ded_sub_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_irr_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_irr_sub.json");
        mockTnqContract("contract_sgl_irr_sub.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_irr_sub_res.json");
    }

    /**
     * 多订单 - 折扣券，IRR, 提前结清场景
     */
    @Test
    public void testV3_sgl_ded_dsc_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_irr_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_irr_dsc.json");
        mockTnqContract("contract_sgl_irr_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_irr_dsc_res.json");
    }


    /**
     * 多订单 - 溢缴款，无优惠券，正常还款场景
     */
    @Test
    public void testV3_mul_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor.json");
        mockTnqContract("contract_mul_nor.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_nor_res.json");
    }

    /**
     * 多订单 - 溢缴款，直减券，正常还款场景
     */
    @Test
    public void testV3_mul_ded_sub_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor_sub.json");
        mockTnqContract("contract_mul_nor_sub.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_nor_sub_res.json");
    }

    /**
     * 多订单 - 溢缴款，折扣券，正常还款场景
     */
    @Test
    public void testV3_mul_ded_dsc_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor_dsc.json");
        mockTnqContract("contract_mul_nor_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_nor_dsc_res.json");
    }

    /**
     * 多订单 - 溢缴款，直减券，提前结清场景(本金部分还)
     */
    @Test
    public void testV3_mul_ded_sub_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_irr_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_irr_sub.json");
        mockTnqContract("contract_mul_irr_sub.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_irr_sub_res.json");
    }

    /**
     * 多订单 - 溢缴款，直减券，提前结清场景(本金全还，利息部分还)
     */
    @Test
    public void testV3_mul_ded_sub_irr_1(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_irr_sub_1_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_irr_sub.json");
        mockTnqContract("contract_mul_irr_sub.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_irr_sub_1_res.json");
    }

    /**
     * 多订单 - 溢缴款，折扣券，提前结清场景
     */
    @Test
    public void testV3_mul_ded_dsc_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_irr_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_irr_dsc.json");
        mockTnqContract("contract_mul_irr_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_mul_irr_dsc_res.json");
    }

    /**
     * 多订单 - 直减券，折扣券，正常还款(byAmount)
     */
    @Test
    public void testV3_sgl_coup_nor_amount(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_coup_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_coup.json");
        mockTnqContract("contract_sgl_nor_coup.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_coup_res.json");
    }

    /**
     * 多订单 - 直减券，折扣券，正常还款(byOrder)
     */
    @Test
    public void testV3_sgl_coup_nor_order(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_coup_ord_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_coup_ord.json");
        mockTnqContract("contract_sgl_nor_coup_ord.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_coup_ord_res.json");
    }

    @Test
    public void coup_2_order_6_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_6_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_6_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_6_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_6_deduct_1_irr_res.json");
    }

    @Test
    public void coup_2_order_4_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_4_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_4_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_4_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_4_deduct_1_irr_res.json");
    }

    @Test
    public void coup_4_order_17_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_4_order_17_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_4_order_17_deduct_1_irr.json");
        mockTnqContract("contract_coup_4_order_17_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_4_order_17_deduct_1_irr_res.json");
    }

    @Test
    public void bill_0715(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_0715_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_0715.json");
        mockTnqContract("contract_0715.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_0715_res.json");
    }

    /**
     * 订单结果分期明细验证不一致
     */
    @Test
    public void coup_2_order_9_deduct_1_irr(){
        //c8cfd643-3604-4b6f-b453-f9f39e8a13fe
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_9_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_9_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_9_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_9_deduct_1_irr_res.json");
    }

    /**
     * 订单结果分期明细验证不一致
     */
    @Test
    public void coup_2_order_8_deduct_1_irr(){
        //d3a936c0-13c3-469b-9fe9-a6e0363609d6
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_8_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_8_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_8_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_8_deduct_1_irr_res.json");
    }

    /**
     * 订单结果结清类型验证不一致
     */
    @Test
    public void coup_0_order_1_deduct_1_001(){
        //ce29e16d-613f-4d49-8bfb-21564e3cfa49
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_001.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_001.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_001_res.json");
    }

    /**
     * 订单结果结清类型验证不一致
     */
    @Test
    public void coup_2_order_2_deduct_1_irr(){
        //38c25460-1810-40e3-ad0b-0de54969173e
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_2_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_2_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_2_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_2_deduct_1_irr_res.json");
    }

    /**
     * 试算结果验证不一致
     */
    @Test
    public void coup_2_order_34_deduct_1_irr(){
        //184ce796-c036-4bb1-8a42-bece651b769f
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_34_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_34_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_34_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_34_deduct_1_irr_res.json");
    }

    /**
     * 订单结果分期明细提前结清手续费验证不一致
     */
    @Test
    public void coup_2_order_9_deduct_1_irr_001(){
        //418a984c-08b3-48ce-a1ca-f5d4ede65016
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_9_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_9_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_9_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_9_deduct_1_irr_001_res.json");
    }

    /**
     * 订单结果优惠金额验证不一致
     */
    @Test
    public void coup_2_order_1deduct_1_irr_001(){
        //bb542521-cc3c-4757-a416-f8be7c03c86d
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_1_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_1_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_1_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_1_deduct_1_irr_res.json");
    }

    /**
     * 订单结果优惠金额验证不一致
     */
    @Test
    public void coup_2_order_1_deduct_1_irr_002(){
        //f6a514ca-f392-48fd-a04d-16c63a5607d9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_1_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_1_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_1_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_1_deduct_1_irr_001_res.json");
    }

    @Test
    public void coup_0_order_1_deduct_1_irr(){
        //db2f564f-e8f7-49ea-bdfe-2afcb4be6c25
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_res.json");
    }

    /**
     * 试算结果验证不一致!
     */
    @Test
    public void coup_2_order_13_deduct_2_irr_001(){
        //b1fa5b18-3530-46bc-9c53-ba35ac97e222
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_13_deduct_2_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_13_deduct_2_irr.json");
        mockTnqContract("contract_coup_2_order_13_deduct_2_irr.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_13_deduct_2_irr_res.json");
    }

    /**
     * 订单结果分期明细提前结清手续费验证不一致!
     * 提前结清手续费差一分
     */
    @Test
    public void coup_0_order_7_deduct_1_irr_001() {
        //46d40763-ca7e-419f-9fbb-d04ccec00057
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_7_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_7_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_0_order_7_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_7_deduct_1_irr_001_res.json");
    }

    @Test
    public void coup_0_order_1_deduct_1_irr_003(){
        //e0d9e976-93aa-40f7-8010-f5ae9b9b8fe9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_003_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr_003.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr_003.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_003_res.json");
    }

    /**
     * 订单结果分期明细提前结清手续费验证不一致!
     */
    @Test
    public void coup_0_order_1_deduct_1_irr_004(){
        //e0d9e976-93aa-40f7-8010-f5ae9b9b8fe9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_004_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr_004.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr_004.json");
        BillRepaymentTrialResp resp  = repayTrialV3Service.billRepaymentTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_004_res.json");
    }

}
