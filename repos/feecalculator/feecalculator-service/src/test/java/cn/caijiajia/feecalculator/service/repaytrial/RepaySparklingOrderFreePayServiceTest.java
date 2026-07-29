package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * sparkling案例
 * 灵活还款案例
 * 不要删除
 */
@Ignore
public class RepaySparklingOrderFreePayServiceTest extends BaseTest {

  @Autowired
  private RepayTrialBizFlowService repayTrialBizFlowService;

  @Autowired
  private OrderInfoService orderInfoService;

  @Autowired
  private OrderService orderService;

  @Autowired
  private RepaySparklingReconTestService repaySparklingReconService;

  public static final String PATH = "free_pay";

  protected void mockTnqContract(String file) {
    TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
    ContractClient mock = Mockito.mock(ContractClient.class);
    Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
    orderService.setContractClient(mock);

    TnqBillRespFeignV2 billData = this.covertContract2Bill(data);
    TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
    Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
    orderInfoService.setTnqBillClientV2(mockBill);
    //mockBankRepayTrial(0);

    LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
    Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
    Mockito.when(loanCoreProxy.queryClsLoanByBillNos(Mockito.any())).thenReturn(billData.getLoanList());
    Mockito.when(loanCoreProxy.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(billData.getLoanList().stream()
            .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity())));
    orderInfoService.setLoanCoreProxy(loanCoreProxy);
//    return data;
  }

  /**
   * tnqBill接口，替换tnqContract
   * @param file
   * @return
   */
  protected TnqBillRespFeignV2 mockTnqBill(String file) {
    TnqBillRespFeignV2 billData = loadTestObj(PATH, file, TnqBillRespFeignV2.class);
    TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
    Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
    orderInfoService.setTnqBillClientV2(mockBill);
    //mockBankRepayTrial(0);

    return billData;
  }

  /*protected  void mockBankRepayTrial(Integer bankRepayTrialAmount){
    BankGateWayClient mock = Mockito.mock(BankGateWayClient.class);
    Mockito.when(mock.repayTrial(Mockito.any(),Mockito.any())).thenReturn(bankRepayTrialAmount);
    orderInfoService.setBankGateWayClient(mock);
    orderService.setBankGateWayClient(mock);
  }*/

  private void validateResult(RepaymentTrialRespV3 result, String fileName) {
    RepaymentTrialRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialRespV3.class);
    System.out.println("sparkling结果打印>>>>>>>>>>>:"+JSON.toJSONString(result));
    repaySparklingReconService.validBizFlowResp(expect,result);
  }

  /**
   * 起息日还款
   * 起息日计息天数算一天
   * 当期本金未还完
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：减去[应还本金]后的金额
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_001_res.json");
  }

  /**
   * 起息日还款
   * 起息日计息天数算一天
   * 部分还利息，未还到本金
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：0
   *
   * 剩余本金：不变
   * 剩余利息：减去[应还利息]后的金额
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_002_res.json");
  }

  /**
   * 非起息日第一天还款，第一天还款
   * 当期本金未还完
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：减去[应还本金]后的金额
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_003_res.json");
  }

  /**
   * 未到期还款
   * 当期本金还完，调增场景
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：0
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：重算
   */
   
  @Test
  public void order_1_deduct_0_004_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_004_res.json");
  }

  /**
   * 到期还款
   * 当期本金还完，不调整场景
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：0
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：不重算
   *
   */
   
  @Test
  public void order_1_deduct_0_005_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_005_res.json");
  }

  /**
   * 计息天数算三天
   * 部分还利息，未还到本金，有已还利息20
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：0
   *
   * 剩余本金：不变
   * 剩余利息：减去[应还利息]后的金额
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_006_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_006_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_006_res.json");
  }

  /**
   * 计息天数算三天
   * 部分还本金，有已还利息20
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）- 20
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：减去[应还本金]后的金额
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_007_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_007_res.json");
  }

  /**
   * 对应案例007
   * 计息天数算三天
   * 部分还本金，有已还利息0
   *
   * 计算规则：
   * 应还利息：按日计息（原始总本金）
   * 应还本金：还款金额 - 应还利息
   *
   * 剩余本金：减去[应还本金]后的金额
   * 剩余利息：按日计息（剩余总本金）
   *
   * 剩余分期：不重算
   */
   
  @Test
  public void order_1_deduct_0_008_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_008_res.json");
  }

  /**
   * 第一期结清且重算后，再次发起还款
   *
   */
   
  @Test
  public void order_1_deduct_0_010_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_010_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_order_1_deduct_0_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_010_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，再次只还利息
   * 计息天数2
   */
   
  @Test
  public void reduce_order_1_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_001_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，再次还款(已还+待还>应还，待还<应还)，部分还本金
   * 计息天数2
   */
   
  @Test
  public void reduce_order_1_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_002_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，部分还本金
   * 计息天数2
   */
   
  @Test
  public void reduce_order_1_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_003_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，本金结清
   * 计息天数2
   */
   
  @Test
  public void reduce_order_1_004_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_004_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，本金结清，超过本金
   * 计息天数2
   */
   
  @Test
  public void reduce_order_1_005_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_005_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，部分还款
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_006_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_006_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_006_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，当期结清，本金刚好还完
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_007_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_007_res.json");
  }

  /**
   * 利息直减券，首期全免，全优惠
   * 已部分还利息，当期结清，超过本金
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_008_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_008_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_008_res.json");
  }

  /**
   * 利息直减券，部分优惠
   * 部分还利息
   * 计息天数4
   */
   
  @Test
  public void reduce_order_1_009_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_009_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_009_res.json");
  }

  /**
   * 利息直减券，部分优惠
   * 部分还本金
   * 计息天数4
   */
   
  @Test
  public void reduce_order_1_010_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_010_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_010_res.json");
  }

  /**
   * 利息直减券，部分优惠
   * 本金结清，超过本金
   * 计息天数4
   */
   
  @Test
  public void reduce_order_1_011_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_011_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_011_res.json");
  }


  /**
   * 利息直减券，部分优惠
   * 部分还利息，利息超过原始应还
   * 计息天数29
   */
   
  @Test
  public void reduce_order_1_012_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_012_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_012_res.json");
  }

  /**
   * 利息直减券，部分优惠
   * 部分还利息
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_013_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_013_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_013_res.json");
  }

  /**
   * 利息直减券，部分优惠
   * 部分还本金
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_014_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_014_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_014_res.json");
  }

  /**
   * 利息直减券，首期全免
   * 部分还本金
   * 到期还款
   */
   
  @Test
  public void reduce_order_1_015_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_015_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_015_res.json");
  }

    /**
     * 利息直减券，全优惠
     * 到期日还款
     * 部分还利息，lastSettlePaidInt=20
     */
     
    @Test
    public void reduce_order_1_016_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_016_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_005.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_016_res.json");
    }

    /**
     * 利息直减券，全优惠
     * 非到期日还款
     * 部分还利息，lastSettlePaidInt=20
     */
     
    @Test
    public void reduce_order_1_017_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_coupon_order_1_irr_017_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("fp_contract_coupon_order_1_deduct_0_irr_005.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "fp_coupon_order_1_irr_017_res.json");
    }

  /**
   * 3期，3期逾期
   * 部分还款，还款金额超过一期
   *
   * 计算规则：
   * 第一期正常还款
   * 第二期部分还款
   *
   * 剩余分期：不重算
   *
   */
   
  @Test
  public void over_order_1_deduct_0_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_over_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_001_res.json");
  }

  /**
   * 3期，2期逾期，最后一期还款
   * 部分还款，还款金额超过一期
   *
   * 计算规则：
   * 第一期正常还款
   * 第二期部分还款
   *
   * 剩余分期：不重算
   *
   */
   
  @Test
  public void over_order_1_deduct_0_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_over_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_002_res.json");
  }

  /**
   * 3期，1期逾期，第二期还款
   * 本金还完，调增场景
   * 第二期灵活还款，本金调整，第三期重算
   *
   * 计算规则：
   * 第一期正常还款
   * 第二期灵活还款：参考【当期本金还完，调增场景】
   *
   * 剩余分期：重算
   *
   */
   
  @Test
  public void over_order_1_deduct_0_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_over_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_003_res.json");
  }

  /**
   * 3期，1期逾期，第二期还款
   * 第二期部分还利息，未还到本金
   *
   * 计算规则：
   * 第一期正常还款
   * 第二期灵活还款：参考【部分还利息，未还到本金】
   *
   * 剩余分期：不重算
   *
   */
   
  @Test
  public void over_order_1_deduct_0_004_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_over_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_004_res.json");
  }

  /**
   * 3期逾期，逾期还款
   * 还款金额超过最后一期待还金额
   *
   * 计算规则：
   * 第一期正常还款
   * 第二期正常还款
   * 第三期正常还款
   *
   * 剩余分期：不重算
   *
   */
   
  @Test
  public void over_order_1_deduct_0_005_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("fp_contract_over_order_1_deduct_0_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_005_res.json");
  }

 @Test
  public void over_order_1_deduct_0_006_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_over_order_1_deduct_0_irr_006_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fp_contract_over_order_1_deduct_0_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_over_order_1_deduct_0_irr_006_res.json");
  }

 @Test
  public void nj_order_1_deduct_0_017_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_017_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_017.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_017_res.json");
  }

  /**
   * 还款试算
   * 提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_001_res.json");
  }

  /**
   * 还款试算
   * 部分还款
   */
   
  @Test
  public void nj_order_1_deduct_0_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_002_res.json");
  }

  /**
   * 还款试算
   * 到期结清
   */
   
  @Test
  public void nj_order_1_deduct_0_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_003_res.json");
  }

  /**
   * 还款试算
   * 逾期还款-部分还款 (逾期不支持部分还款)
   */
   
  @Test
  public void nj_over_order_1_deduct_0_004_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_004_res.json");
  }

  /**
   * 还款试算
   * 逾期还款+当期还款 (逾期，非逾期不支持一起还款)
   */
   
  @Test
  public void nj_over_order_1_deduct_0_005_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_005_res.json");
  }

    /**
     * 还款试算
     * 多次部分还款
     */
     
    @Test
    public void nj_order_1_deduct_0_006_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_006_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("nj_contract_order_1_deduct_0_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_006_res.json");
    }

    /**
     * 还款试算
     * 多次部分还款
     */
     
    @Test
    public void nj_order_1_deduct_0_007_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_007_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("nj_contract_order_1_deduct_0_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_007_res.json");
    }

    /**
     * 入账试算，资方回灌
     * 部分还款
     */
     
    @Test
    public void nj_order_1_deduct_0_008_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_008_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("nj_contract_order_1_deduct_0_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_008_res.json");
    }

    /**
     * 入账试算，资方回灌
     * 多次部分还款
     */
     
    @Test
    public void nj_order_1_deduct_0_009_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_009_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("nj_contract_order_1_deduct_0_irr_004.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_009_res.json");
    }

  /**
   * 入账试算，资方回灌 资方本息与试算本息不一致
   * 提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_010_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_010_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_010_res.json");
  }

  /**
   * 入账试算，资方回灌 资方本息与试算本息不一致
   * 提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_011_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_011_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_011_res.json");
  }

   
  @Test
  public void nj_order_1_deduct_0_012_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_012_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_012_res.json");
  }

  /**
   * 第三期已部分还款，再次部分还款
   */
   
  @Test
  public void nj_order_1_deduct_0_013_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_013_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_008.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_013_res.json");
  }

  /**
   * 第三期已部分还款，再次发起提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_014_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_014_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_008.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_014_res.json");
  }

  /**
   * 第三期已部分还款，再次发起提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_015_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_015_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_009.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_015_res.json");
  }

  /**
   * 部分已还，再次发起提前结清
   */
   
  @Test
  public void nj_order_1_deduct_0_016_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_016_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_010.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_016_res.json");
  }

    /**
     * 利息减免券
     * 起息日还款
     * 本金部分还，无利息
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_001_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_001_res.json");
    }

    /**
     * 利息减免券
     * 起息日还款
     * 利息部分还，未还到本金
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_002_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_002_res.json");
    }

    /**
     * 利息减免券
     * 起息日还款
     * 部分还款超过本金
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_003_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_003_res.json");
    }

    /**
     * 利息减免券
     * 第5天还款
     * 部分还款超过本金
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_004_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_004_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_004_res.json");
    }

    /**
     * 利息减免券
     * 到期部分还款
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_005_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_005_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_005_res.json");
    }

    /**
     * 利息减免券
     * 到期结清
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_006_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_006_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_006_res.json");
    }

    /**
     * 利息减免券
     * 到期超过本金
     *
     */
     
    @Test
    public void nj_reduce_order_1_deduct_0_007_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_coupon_order_1_deduct_0_irr_007_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("nj_contract_coupon_order_1_deduct_0_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_coupon_order_1_deduct_0_irr_007_res.json");
    }


    /**
   * 首期到期还款
   */
   
  @Test
  public void fm_order_1_deduct_0_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_001_res.json");
  }

  /**
   * 提前部分还款
   */
   
  @Test
  public void fm_order_1_deduct_0_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_002_res.json");
  }

  /**
   * 已部分还款，再次部分还款
   */
   
  @Test
  public void fm_order_1_deduct_0_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_003_res.json");
  }

  /**
   * 多次部分还款
   */
   
  @Test
  public void fm_order_1_deduct_0_004_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_004_res.json");
  }

  /**
   * 部分还款 + 提前结清
   */
   
  @Test
  public void fm_order_1_deduct_0_005_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_005_res.json");
  }

  /**
   * 返现 全回灌提前结清
   */
   
  @Test
  public void fm_rebate_order_1_deduct_0_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_rebate_order_1_deduct_0_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_rebate_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_rebate_order_1_deduct_0_irr_001_res.json");
  }

  /**
   * 返现 全回灌到期还款
   */
   
  @Test
  public void fm_rebate_order_1_deduct_0_002_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_rebate_order_1_deduct_0_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_rebate_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_rebate_order_1_deduct_0_irr_002_res.json");
  }

  /**
   * 返现 全回灌到期部分还款
   */
   
  @Test
  public void fm_rebate_order_1_deduct_0_003_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_rebate_order_1_deduct_0_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_rebate_contract_order_1_deduct_0_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_rebate_order_1_deduct_0_irr_003_res.json");
  }

  /**
   * 富民非首期提前结清
   * - 提前结清标示（返回非提前结清）问题
   *
   */
   
  @Test
  public void fm_order_1_deduct_0_006_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_006_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_006_res.json");
  }

  /**
   * 富民跨日提前结清
   * - 跨日问题，资方实收超过已扣金额
   *
   */

  @Test
  public void fm_order_1_deduct_0_007_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fm_order_1_deduct_0_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fm_contract_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fm_order_1_deduct_0_irr_007_res.json");
  }

  /**
   * 小贷灵活还款
   * 扣款明细 分期amount成分未返回，核新报错问题修复
   */

  @Test
  public void order_1_deduct_0_011_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_011_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fp_contract_order_1_deduct_0_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_011_res.json");
  }

  /**
   * 生产问题
   * 南京灵活还款 - 还款试算无回灌计划
   * 无异常-记录案例
   */
  @Test
  public void nj_order_1_deduct_0_019_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_017_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_017.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_017_res.json");
  }

  /**
   * 生产问题 - 待产品提供解决方案
   * 南京灵活还款 - 入账试算有回灌计划
   * 异常:成分不恒等,资方剩余金额重算的计划最后一期金额超过数禾计算,保费负值 报错
   */
  @Test
  public void nj_order_1_deduct_0_018_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_018_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_order_1_deduct_0_irr_017.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_018_res.json");
  }

  /**
   * 小贷加担保
   */
  @Test
  public void fp_order_1_deduct_0_019_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "fp_order_1_deduct_0_irr_012_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("fp_contract_order_1_deduct_0_irr_012.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "fp_order_1_deduct_0_irr_012_res.json");
  }

  /**
   * 小贷加担保/南京灵活还款
   * 到期结清,再次还款,还款算到下一期本金,不计利息
   * 还款金额未超过当期本金
   */
  @Test
  public void nj_order_1_deduct_0_020_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_020_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_coupon_order_1_deduct_0_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_020_res.json");
  }

  /**
   * 小贷加担保/南京灵活还款
   * 到期结清,再次还款,还款算到下一期本金,不计利息
   * 还款金额超过当期本金
   */
  @Test
  public void nj_order_1_deduct_0_021_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_021_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_coupon_order_1_deduct_0_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_021_res.json");
  }

  /**
   * 小贷加担保/南京灵活还款
   * 到期结清,再次发起订单结清
   */
  @Test
  public void nj_order_1_deduct_0_022_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_0_irr_022_req.json", RepaymentTrialReqV3.class);
    mockTnqBill("nj_contract_coupon_order_1_deduct_0_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "nj_order_1_deduct_0_irr_022_res.json");
  }

}
