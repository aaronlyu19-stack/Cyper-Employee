package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.RepayTrialReconService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *  账单制还款试算测试类
 * </pre>
 * Created by maxinyu on 2021-04-07.
 */
@Deprecated
@Ignore
public class RepaymentTrialBillTest extends BaseTest {

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private RepayTrialReconService repayTrialReconService;

    public static final String PATH = "case_bill_data";

    private void validateResult(BillRepaymentTrialResp result, String fileName) {
        BillRepaymentTrialResp expect = loadTestObj(PATH, fileName, BillRepaymentTrialResp.class);
        repayTrialReconService.validBillBizFlowResp(result,expect);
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
     * 订单mock - bizflow流程
     * @param file
     * @return
     */
    protected TNQContractRespFeign mockTnqContract(String file) {
        TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
        ContractClient mock = Mockito.mock(ContractClient.class);
        Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);


        LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
        Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
//        Mockito.when(loanCoreProxy.queryClsLoanByBillNos(Mockito.any())).thenReturn(billData.getLoanList());
//        Mockito.when(loanCoreProxy.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(billData.getLoanList().stream()
//                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity())));
        orderInfoService.setLoanCoreProxy(loanCoreProxy);

        return data;
    }

    /**
     * @优惠券提前结清场景异常
     * 单订单 - 直减券，提前结清场景(byOrder)
     */
    @Test
    public void testBF_rpy(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_rpy_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_rpy.json");
        mockTnqContract("contract_rpy.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_v3_rpy_res.json");
    }

    /**
     * 单订单 - 溢缴款，提前结清场景
     */
    @Test
    public void testBF_2(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_v3_2_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_2.json");
        mockTnqContract("contract_2.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_v3_2_res.json");
    }

    /**
     * 多订单 - 无优惠券，正常还款场景
     */
    @Test
    public void testBF_sgl_ded_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor.json");
        mockTnqContract("contract_sgl_nor.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_res.json");
    }

    /**
     * 多订单 - 直减券，正常还款场景
     */
    @Test
    public void testBF_sgl_ded_sub_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_sub.json");
        mockTnqContract("contract_sgl_nor_sub.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_sub_res.json");
    }

    /**
     * 多订单 - 折扣券，正常还款场景
     */
    @Test
    public void testBF_sgl_ded_dsc_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_dsc.json");
        mockTnqContract("contract_sgl_nor_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_dsc_res.json");
    }


    /**
     * @优惠券提前结清场景异常
     * 多订单 - 直减券，IRR, 提前结清场景
     */
    @Test
    public void testBF_sgl_ded_sub_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_irr_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_irr_sub.json");
        mockTnqContract("contract_sgl_irr_sub.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_irr_sub_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 多订单 - 折扣券，IRR, 提前结清场景
     */
    @Test
    public void testBF_sgl_ded_dsc_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_irr_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_irr_dsc.json");
        mockTnqContract("contract_sgl_irr_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_irr_dsc_res.json");
    }


    /**
     * 多订单 - 溢缴款，无优惠券，正常还款场景
     */
    @Test
    public void testBF_mul_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor.json");
        mockTnqContract("contract_mul_nor.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_mul_nor_res.json");
    }

    /**
     * 多订单 - 溢缴款，直减券，正常还款场景
     */
    @Test
    public void testBF_mul_ded_sub_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor_sub.json");
        mockTnqContract("contract_mul_nor_sub.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_mul_nor_sub_res.json");
    }

    /**
     * 多订单 - 溢缴款，折扣券，正常还款场景
     */
    @Test
    public void testBF_mul_ded_dsc_nor(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_nor_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_nor_dsc.json");
        mockTnqContract("contract_mul_nor_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_mul_nor_dsc_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 多订单 - 溢缴款，直减券，提前结清场景
     */
    @Test
    public void testBF_mul_ded_sub_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_irr_sub_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_irr_sub.json");
        mockTnqContract("contract_mul_irr_sub.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_mul_irr_sub_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 多订单 - 溢缴款，折扣券，提前结清场景
     */
    @Test
    public void testBF_mul_ded_dsc_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_mul_irr_dsc_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_mul_irr_dsc.json");
        mockTnqContract("contract_mul_irr_dsc.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_mul_irr_dsc_res.json");
    }

    /**
     * 多订单 - 直减券，折扣券，正常还款(byAmount)
     */
    @Test
    public void testBF_sgl_coup_nor_amount(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_coup_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_coup.json");
        mockTnqContract("contract_sgl_nor_coup.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_coup_res.json");
    }

    /**
     * 多订单 - 直减券，折扣券，正常还款(byOrder)
     */
    @Test
    public void testBF_sgl_coup_nor_order(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_sgl_nor_coup_ord_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_sgl_nor_coup_ord.json");
        mockTnqContract("contract_sgl_nor_coup_ord.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_sgl_nor_coup_ord_res.json");
    }

    @Test
    public void coup_2_order_6_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_6_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_6_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_6_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_6_deduct_1_irr_res.json");
    }

    /**
     * 入账试算，NONE优惠券部分结清
     */
    @Test
    public void coup_2_order_4_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_4_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_4_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_4_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_4_deduct_1_irr_res.json");
    }

    /**
     * 对账差异 - 无法对平
     * EP202106121041470
     * 原始：fee:13,w:31
     * 优惠后：fee:7,w:16
     * 提前结清总应还：44
     * 结清利息：7 - 10
     * 结清担保费：16 - 24
     * 提前结清手续费：21 - 10
     */
    @Test
    public void coup_4_order_17_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_4_order_17_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_4_order_17_deduct_1_irr.json");
        mockTnqContract("contract_coup_4_order_17_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_4_order_17_deduct_1_irr_res.json");
    }

    @Test
    public void coup_2_order_3_deduct_1_irr(){
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_3_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_3_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_3_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_3_deduct_1_irr_res.json");
    }

    @Test
    public void coup_0_order_1_deduct_1_irr(){
        //db2f564f-e8f7-49ea-bdfe-2afcb4be6c25
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 订单结果分期明细验证不一致
     */
    @Test
    public void coup_2_order_9_deduct_1_irr(){
        //c8cfd643-3604-4b6f-b453-f9f39e8a13fe
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_9_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_9_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_9_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_9_deduct_1_irr_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 订单结果分期明细验证不一致
     */
    @Test
    public void coup_2_order_8_deduct_1_irr(){
        //d3a936c0-13c3-469b-9fe9-a6e0363609d6
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_8_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_8_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_8_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_8_deduct_1_irr_res.json");
    }


    /**
     * 挡板分期计划，已还分期息费差2分（bizfow少）
     */
    @Test
    public void coup_0_order_1_deduct_1_001(){
        //ce29e16d-613f-4d49-8bfb-21564e3cfa49 --443b93d0-1409-4eb8-b064-bd43638f6a56
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_001.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_001_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 订单结果结清类型验证不一致
     */
    @Test
    public void coup_2_order_2_deduct_1_irr(){
        //38c25460-1810-40e3-ad0b-0de54969173e
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_2_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_2_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_2_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_2_deduct_1_irr_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 订单结果分期明细提前结清手续费验证不一致
     */
    @Test
    public void coup_2_order_9_deduct_1_irr_001(){
        //418a984c-08b3-48ce-a1ca-f5d4ede65016
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_9_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_9_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_9_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_9_deduct_1_irr_001_res.json");
    }

    /**
     * @订单结果分期汇总金额验证不一致!!
     * 订单结果优惠金额验证不一致
     */
    @Test
    public void coup_2_order_1_deduct_1_irr_001(){
        //bb542521-cc3c-4757-a416-f8be7c03c86d
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_1_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_1_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_1_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_1_deduct_1_irr_res.json");
    }

    /**
     * @订单结果分期汇总金额验证不一致!!
     * 订单结果优惠金额验证不一致
     */
    @Test
    public void coup_2_order_1_deduct_1_irr_002(){
        //f6a514ca-f392-48fd-a04d-16c63a5607d9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_1_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_1_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_1_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_1_deduct_1_irr_001_res.json");
    }


    /**
     * @优惠券提前结清场景异常
     * 试算结果分期成分明细验证不一致!
     * 息费金额相等，分配不一致
     */
    @Test
    public void coup_2_order_15_deduct_1_irr_001(){
        //dbb7f177-fb4d-4b25-bbbd-cb091d97b07c
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_15_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_15_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_15_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_15_deduct_1_irr_001_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 试算结果分期成分明细验证不一致!
     * 息费金额相等，分配不一致
     */
    @Test
    public void coup_2_order_5_deduct_2_irr_001(){
        //3ed50c41-4d0a-4e78-8704-6219441f8772
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_5_deduct_2_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_5_deduct_2_irr_001.json");
        mockTnqContract("contract_coup_2_order_5_deduct_2_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_5_deduct_2_irr_001_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 试算结果分期成分明细验证不一致!
     * 息费金额相等，提前结清手续费不等
     */
    @Test
    public void coup_2_order_1_deduct_1_003(){
        //0828a093-938e-48f3-9176-7106ff7de637
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_1_deduct_1_003_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_1_deduct_1_003.json");
        mockTnqContract("contract_coup_2_order_1_deduct_1_003.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_1_deduct_1_003_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 订单结果分期明细验证不一致!!
     * 利息，保费，提前结清手续费不一致
     */
    @Test
    public void coup_2_order_5_deduct_1_irr_001(){
        //a8238ad5-48ff-4399-95d1-02290520a22b
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_5_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_5_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_5_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_5_deduct_1_irr_001_res.json");
    }

    /**
     * @优惠券提前结清场景异常
     * 试算结果分期成分明细验证不一致!
     * 利息，保费，提前结清手续费不一致
     */
    @Test
    public void coup_2_order_12_deduct_1_irr_001(){
        //ab2d6e9b-bf27-43ad-b660-9e9e1e715fa9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_12_deduct_1_irr_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_12_deduct_1_irr.json");
        mockTnqContract("contract_coup_2_order_12_deduct_1_irr.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_12_deduct_1_irr_res.json");
    }

    /**
     * 入账顺序不一致
     */
    @Test
    public void coup_0_order_3_deduct_1_irr_001(){
        //242f3b0e-18d6-43b4-8219-e36856ab17a6
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_3_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_3_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_0_order_3_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_3_deduct_1_irr_001_res.json");
    }

    /**
     * @获取已入账订单验证不一致异常!
     * 订单结果分期明细验证不一致!!
     * 获取入账之后的订单信息 - 可忽略
     */
    @Test
    public void coup_0_order_1_deduct_1_irr_001(){
        //b560b9c0-7420-4db5-b54e-3ac22a4736c1
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_001_res.json");
    }


    /**
     * @获取已入账订单验证不一致异常!
     * 订单结果分期明细验证不一致!!
     * 获取入账之后的订单信息 - 可忽略
     */
    @Test
    public void coup_0_order_2_deduct_1_irr_001(){
        //e6dfc81d-0397-4789-b3c2-bd7594aded52
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_2_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_2_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_0_order_2_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_2_deduct_1_irr_001_res.json");
    }

    /**
     * 获取已入账订单 结果不一致
     */
    @Test
    public void coup_0_order_1_deduct_1_irr_002(){
        //b457e70d-50e2-46f9-9cf1-c3ffcc07e723
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_002_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr_002.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr_002.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_002_res.json");
    }

    /**
     * 订单结果结清类型验证不一致!
     * coupType=NONE不校验
     */
    @Test
    public void coup_2_order_2_deduct_1_irr_001(){
        //5ba670d3-fdb6-45ca-8833-97a6986a023a
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_2_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_2_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_2_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_2_deduct_1_irr_001_res.json");
    }

    /**
     * 订单结果结清类型验证不一致!
     * coupType=NONE不校验
     */
    @Test
    public void coup_2_order_7_deduct_1_irr_001(){
        //6af03a0b-7597-4938-a430-a19575ed34e6
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_2_order_7_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_2_order_7_deduct_1_irr_001.json");
        mockTnqContract("contract_coup_2_order_7_deduct_1_irr_001.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_2_order_7_deduct_1_irr_001_res.json");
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
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_7_deduct_1_irr_001_res.json");
    }

    /**
     * 订单结果分期明细提前结清手续费验证不一致!
     */
    @Test
    public void coup_0_order_1_deduct_1_irr_003(){
        //e0d9e976-93aa-40f7-8010-f5ae9b9b8fe9
        BillRepaymentTrialReq req = loadTestObj(PATH, "repay_bill_coup_0_order_1_deduct_1_irr_003_req.json", BillRepaymentTrialReq.class);
        mockTNTStmtQuery("tntstmt_coup_0_order_1_deduct_1_irr_003.json");
        mockTnqContract("contract_coup_0_order_1_deduct_1_irr_003.json");
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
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
        BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
        validateResult(resp, "repay_bill_coup_0_order_1_deduct_1_irr_004_res.json");
    }

}
