package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * sparkling案例
 */
@Ignore
public class RepaySparklingBillServiceTest extends BaseTest {

  @Autowired
  private RepayTrialBizFlowService repayTrialBizFlowService;

  @Autowired
  private OrderInfoService orderInfoService;

  @Autowired
  private RepaySparklingReconTestService repaySparklingReconService;

  public static final String PATH = "repay_bill";

  private void validateResult(BillRepaymentTrialResp result, String fileName) {
    BillRepaymentTrialResp expect = loadTestObj(PATH, fileName, BillRepaymentTrialResp.class);
    repaySparklingReconService.validBillBizFlowResp(result,expect);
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
  protected void mockTnqContract(String file) {
    TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
    ContractClient mock = Mockito.mock(ContractClient.class);
    Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);

    TnqBillRespFeignV2 billData = this.covertContract2Bill(data);
    TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
    Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
    orderInfoService.setTnqBillClientV2(mockBill);


    LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
    Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
    Mockito.when(loanCoreProxy.queryClsLoanByBillNos(Mockito.any())).thenReturn(billData.getLoanList());
    Mockito.when(loanCoreProxy.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(billData.getLoanList().stream()
            .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity())));
    orderInfoService.setLoanCoreProxy(loanCoreProxy);
  }

   
  @Test
  public void coup_1_order_1_deduct_2_irr_001(){
    //3d0c3fc3-86cf-4fe3-a2e3-c036af9bc60c
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_1_order_1_deduct_2_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_1_order_1_deduct_2_irr_001.json");
    mockTnqContract("bill_contract_coup_1_order_1_deduct_2_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_1_order_1_deduct_2_irr_001_res.json");
  }

   
  @Test
  public void coup_1_order_4_deduct_3_irr_001(){
    //d2e1be4a-6d2e-48f4-a96a-32e4127e6c3c
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_1_order_4_deduct_3_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_1_order_4_deduct_3_irr_001.json");
    mockTnqContract("bill_contract_coup_1_order_4_deduct_3_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_1_order_4_deduct_3_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_2_deduct_1_irr_001(){
    //5ba670d3-fdb6-45ca-8833-97a6986a023a
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_2_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_2_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_2_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_2_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_7_deduct_1_irr_001(){
    //6af03a0b-7597-4938-a430-a19575ed34e6
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_7_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_7_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_7_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_7_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_0_order_7_deduct_1_irr_001() {
    //46d40763-ca7e-419f-9fbb-d04ccec00057
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_0_order_7_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_0_order_7_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_0_order_7_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_0_order_7_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_0_order_1_deduct_1_irr_003(){
    //e0d9e976-93aa-40f7-8010-f5ae9b9b8fe9
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_0_order_1_deduct_1_irr_003_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_0_order_1_deduct_1_irr_003.json");
    mockTnqContract("bill_contract_coup_0_order_1_deduct_1_irr_003.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_0_order_1_deduct_1_irr_003_res.json");
  }

   
  @Test
  public void coup_0_order_1_deduct_1_irr_004(){
    //e0d9e976-93aa-40f7-8010-f5ae9b9b8fe9
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_0_order_1_deduct_1_irr_004_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_0_order_1_deduct_1_irr_004.json");
    mockTnqContract("bill_contract_coup_0_order_1_deduct_1_irr_004.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_0_order_1_deduct_1_irr_004_res.json");
  }

   
  @Test
  public void coup_2_order_9_deduct_1_irr_001(){
    //418a984c-08b3-48ce-a1ca-f5d4ede65016
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_9_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_9_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_9_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_9_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_1_deduct_1_irr_001(){
    //f6a514ca-f392-48fd-a04d-16c63a5607d9
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_1_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_1_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_1_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_1_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_1_deduct_1_irr_002(){
    //bb542521-cc3c-4757-a416-f8be7c03c86d
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_1_deduct_1_irr_002_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_1_deduct_1_irr_002.json");
    mockTnqContract("bill_contract_coup_2_order_1_deduct_1_irr_002.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_1_deduct_1_irr_002_res.json");
  }

   
  @Test
  public void coup_2_order_15_deduct_1_irr_001(){
    //dbb7f177-fb4d-4b25-bbbd-cb091d97b07c
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_15_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_15_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_15_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_15_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_5_deduct_2_irr_001(){
    //3ed50c41-4d0a-4e78-8704-6219441f8772
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_5_deduct_2_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_5_deduct_2_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_5_deduct_2_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_5_deduct_2_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_1_deduct_1_003(){
    //0828a093-938e-48f3-9176-7106ff7de637
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_1_deduct_1_003_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_1_deduct_1_003.json");
    mockTnqContract("bill_contract_coup_2_order_1_deduct_1_003.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_1_deduct_1_003_res.json");
  }

   
  @Test
  public void coup_2_order_5_deduct_1_irr_001(){
    //a8238ad5-48ff-4399-95d1-02290520a22b
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_5_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_5_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_5_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_5_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_2_order_12_deduct_1_irr_001(){
    //ab2d6e9b-bf27-43ad-b660-9e9e1e715fa9
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_2_order_12_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_2_order_12_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_2_order_12_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_2_order_12_deduct_1_irr_001_res.json");
  }

   
  @Test
  public void coup_0_order_3_deduct_1_irr_001(){
    //242f3b0e-18d6-43b4-8219-e36856ab17a6
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_0_order_3_deduct_1_irr_001_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_0_order_3_deduct_1_irr_001.json");
    mockTnqContract("bill_contract_coup_0_order_3_deduct_1_irr_001.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_0_order_3_deduct_1_irr_001_res.json");
  }

  /**
   * 多扣款单，有扣款单未入账场景
   */
   
  @Test
  public void coup_0_order_1_deduct_1_irr_005(){
    BillRepaymentTrialReq req = loadTestObj(PATH, "bill_coup_0_order_1_deduct_1_irr_005_req.json", BillRepaymentTrialReq.class);
    mockTNTStmtQuery("bill_stmt_coup_0_order_1_deduct_1_irr_005.json");
    mockTnqContract("bill_contract_coup_0_order_1_deduct_1_irr_005.json");
    BillRepaymentTrialResp resp  = repayTrialBizFlowService.billRepayTrial(req);
    validateResult(resp, "bill_coup_0_order_1_deduct_1_irr_005_res.json");
  }

}
