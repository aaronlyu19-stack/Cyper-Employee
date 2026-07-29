package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.RepayTrialReconService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import com.alibaba.fastjson.JSON;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

@Deprecated
@Ignore
public class ControllerTest extends BaseTest {

  @Autowired
  private RepayTrialBizFlowService repayTrialBizFlowService;

  @Autowired
  private OrderInfoService orderInfoService;

  @Autowired
  private OrderService orderService;

  @Autowired
  private RepayTrialReconService repayTrialReconService;

  public static final String PATH = "case_data";

  protected TNQContractRespFeign mockTnqContract(String file) {
    TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
    ContractClient mock = Mockito.mock(ContractClient.class);
    Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
    orderService.setContractClient(mock);
    mockBankRepayTrial(0);


    LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
    Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
    orderInfoService.setLoanCoreProxy(loanCoreProxy);
    return data;
  }

  protected  void mockBankRepayTrial(Integer bankRepayTrialAmount){
    BankGateWayClient mock = Mockito.mock(BankGateWayClient.class);
    Mockito.when(mock.repayTrial(Mockito.any(),Mockito.any())).thenReturn(bankRepayTrialAmount);
    orderService.setBankGateWayClient(mock);
  }

  private void validateResult(RepaymentTrialRespV3 result, String fileName) {
    RepaymentTrialRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialRespV3.class);
    repayTrialReconService.validBizFlowResp(expect,result);
  }

  /**
   * 多订单-多期还款
   */
  @Test
  public void order_2_deduct_1_by_order() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_1_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_1_res.json");
  }

  /**
   * 单订单 - 逾期，结清
   */
  @Test
  public void order_1_deduct_1_by_amt() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_2_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_2.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_2_res.json");
  }

  /**
   * 单订单 - 逾期，部分还款
   */
  @Test
  public void order_1_deduct_1_part_amt() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_3_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_2.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_3_res.json");
  }


  /**
   * 多订单 - 逾期 ，全部结清
   */
  @Test
  public void order_2_deduct_1_normal_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_8_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_8.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_8_res.json");
  }

  /**
   * 多订单 - 逾期 ，部分结清
   */
  @Test
  public void order_2_deduct_1_part_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_9_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_8.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_9_res.json");
  }

  /**
   * 单订单 - IRR, 多扣款单，最后一期-逾期
   */
  @Test
  public void order_1_deduct_2_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_ded_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ded.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    String jsonResult = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "repay_v3_ded_res.json");
  }


  /**
   * 单订单 - 多扣款单，提前结清
   */
  @Test
  public void order_1_deduct_2_early_irr_2() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_plan_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_plan.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_plan_res.json");
  }

  /**
   * 多订单 - 多扣款单，正常还款
   */
  @Test
  public void order_2_deduct_2_normal_2() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_mul_ded_nor_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_mul_ded_nor.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_mul_ded_nor_res.json");
  }

  /**
   * 多订单 - 单扣款单，正常还款
   */
  @Test
  public void order_2_deduct_1_normal() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_nor_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_nor.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_nor_res.json");
  }

  /**
   * @试算结果分期明细汇总验证不一致!
   * 多订单 - 多扣款单，IRR, 提前结清
   */
  @Test
  public void order_2_deduct_2_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_mul_ded_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_mul_ded_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_mul_ded_irr_res.json");
  }

  /**
   * 一个订单 逾期还款，所有成分
   */
  @Test
  public void order_1_deduct_1_overdue_all() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_term_overdue_11_12.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_overdue_2_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_term_overdue_11_12_res.json");
  }

  /**
   * 多订单 - 直销 全部提前结清
   */
  @Test
  public void order_2_deduct_1_early_zx() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_6_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_6.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_6_res.json");
  }

  /**
   * 多订单 - 直销 本息提前结清
   */
  @Test
  public void order_2_deduct_1_early_prin_int_zx() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_7_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_6.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_7_res.json");
  }

  /**
   * 一个订单 最后提前结清,irr
   */
  @Test
  public void order_1_deduct_1_early_irr_12() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_term_12.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_last_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_term_12_res.json");
  }

  /**
   * 单订单 - 单扣款单，依赖资方试算，IRR, 提前结清
   */
  @Test
  public void order_1_deduct_1_bank_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_bnk_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_bnk_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_bnk_irr_res.json");
  }

  /**
   * 单订单 - 单扣款单，中原消金,首期正常还款
   */
  @Test
  public void order_1_deduct_1_zyxj_normal() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_zyxj_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_zyxj.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_zyxj_res.json");
  }

  /**
   * 单订单 - 单扣款单，中原消金,提前结清
   */
  @Test
  public void order_1_deduct_1_zyxj_early() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_zyxj_early_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_zyxj_early.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_zyxj_early_res.json");
  }

  /**
   * 单订单 - 单扣款单，byday, 提前结清(2/3)
   */
  @Test
  public void order_1_deduct_1_early_byday() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_byday_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_byday.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_byday_res.json");
  }

  /**
   * 单订单 - 单扣款单，byfull, 提前结清(3/12)
   */
  @Test
  public void order_1_deduct_1_early_full() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_full_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_full.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_full_res.json");
  }

  /**
   * 单订单 - 单扣款单，apr, 提前结清(1/3)
   */
  @Test
  public void order_1_deduct_1_early_apr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_apr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_apr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_apr_res.json");
  }

  /**
   *
   */
  @Test
  public void sc_06_23_req() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "sc_06_23_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("sc_06_23_contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "sc_06_23_res.json");
  }

  @Test
  public void sc_order_1_deduct_1_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_001_res.json");
  }

  @Test
  public void sc_06_25_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "sc_06_25_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("sc_06_25_contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "sc_06_25_res.json");
  }

  /**
   * 7/12 按日计息
   */
  @Test
  public void sc_order_1_deduct_1_day_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_003_res.json");
  }

  /**
   * 10/12 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_1_irr_003() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_res.json");
  }

  /**
   * 10/12 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_1_irr_004() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_004_res.json");
  }

  /**
   * 6/12 IRR挡板
   */
  @Test
  public void order_1_deduct_1_bank_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_bnk_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_bnk_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_bnk_irr_001_res.json");
  }

  /**
   * 9/12 IRR挡板 - 对不上
   * irr挡板分期计划返回多一分钱，未能提前结清
   */
  @Test
  public void sc_order_1_deduct_1_irr_005() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_005_res.json");
  }

  /**
   * @订单结果分期汇总金额验证不一致!!
   */
  @Test
  public void sc_order_1_deduct_2_pf_irr_001() {
    //001aaf68-6da6-45cf-9a7d-882266b1e0f9
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_2_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_2_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_2_irr_001_res.json");
  }

  /**
   * 提前结清总应收273，手续费311，担保费0，提前结清总手续费-38
   * 此时提前结清手续费应取0
   */
  @Test
  public void order_1_deduct_1_irr_002() {
    //4c3f311c-1d69-4c26-b12f-f32dfd21bc8b
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_002_res.json");
  }

  /**
   * @sparking计算成分不恒等 -- 资金返回错误
   * 中原分润 逾期还款，罚息未还后值为负postLeftValue=-8559
   * 客户账没有罚息：0，中原回灌计划有罚息：8559
   */
  @Test
  public void order_1_deduct_1_zyfr_irr_001() {
    //54d2b3b5-7d1a-4878-9d78-bbf0b031c6f4
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_zyfr_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_zyfr_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_zyfr_irr_001_res.json");
  }

  /**
   * 中原分润 部分还款订单结果分期amount金额不一致
   */
  @Test
  public void order_1_deduct_1_zyfr_irr_002() {
    //2b9c2e13-c35c-4ff5-8023-53478bb8d83f
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_zyfr_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_zyfr_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_zyfr_irr_002_res.json");
  }

  /**
   * @订单结果个数验证不一致!
   * 入账订单数不一致，提前结清导致订单结清类型不一致，v3非提前结清，入账订单多余bizflow
   * 提前结清分析不一致，分期排序不一致
   */
  @Test
  public void order_1_deduct_1_irr_004() {
    //6ab25ef4-5b76-41c9-a85e-89697fb8f7b3
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_004_res.json");
  }

  /**
   * 中原分润 订单结果分期汇总金额验证不一致!!
   */
  @Test
  public void order_1_deduct_1_zyfr_irr_003() {
    //73f121c4-4364-4058-9359-46f90c13f099
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_zyfr_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_zyfr_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_zyfr_irr_003_res.json");
  }

  /**
   * @试算结果分期明细汇总验证不一致!
   */
  @Test
  public void order_1_deduct_2_pf_irr_001() {
    //b0d25da0-077c-4a4e-9ea9-9184887050f4
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_pf_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_pf_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_pf_irr_001_res.json");
  }

  /**
   * @试算结果分期成分明细汇总验证不一致!
   */
  @Test
  public void order_1_deduct_2_pf_irr_002() {
    //f427a617-132e-462f-b01e-32f7cfceb928
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_pf_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_pf_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_pf_irr_002_res.json");
  }


  /**
   * @试算结果分期成分明细汇总验证不一致!
   */
  @Test
  public void order_1_deduct_2_irr_001() {
    //1369a24d-1a74-4a46-bb70-7dfb67144daa
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_irr_001_res.json");
  }

  /**
   * @订单结果个数验证不一致!
   * 试算结果验证不一致!
   */
  @Test
  public void order_8_deduct_1_irr_001() {
    //a8550551-60a1-4fdd-a444-eade3b8a3fc2
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_8_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_8_deduct_1_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_8_deduct_1_irr_001_res.json");
  }


  /**
   * 试算结果分期成分明细验证不一致!
   */
  @Test
  public void order_1_deduct_1_irr_005() {
    //ed94960c-54f6-4dc6-a96f-2f8bdc3a6f69
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_005_res.json");
  }

  /**
   * TODO
   * @空指针异常
   * 试算结果分期成分明细验证不一致!
   */
  @Test
  public void order_9_deduct_1_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_9_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_9_deduct_1_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_9_deduct_1_irr_001_res.json");
  }

  /**
   * @获取已入账订单验证不一致异常!
   */
  @Test
  public void order_1_deduct_1_irr_006() {
    //3b93d761-3b18-42d1-aad0-fc8fb3960cf6
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_006_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_006.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_006_res.json");
  }

  /**
   * @试算结果分期明细汇总验证不一致!
   * 两个扣款单，1部分还本金，2全部结清
   */
  @Test
  public void order_1_deduct_2_irr_002() {
    //e5ceb54b-114b-4c5e-8862-e2b4d36f9814
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_irr_002_res.json");
  }

  /**
   * @试算结果分期成分明细汇总验证不一致!
   */
  @Test
  public void order_1_deduct_2_pf_irr_003() {
    //84ea7cfd-e92d-4cd2-be98-dc48989df44d
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_pf_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_pf_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_pf_irr_003_res.json");
  }

  /**
   * 返现
   * 使用31天，免息30天
   */
  @Test
  public void order_1_deduct_1_rebate_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_rebate_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_rebate_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_rebate_irr_001_res.json");
  }

  /**
   * 返现
   * 使用31天，免息7天
   */
  @Test
  public void order_1_deduct_1_rebate_irr_002() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_rebate_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_rebate_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_rebate_irr_002_res.json");
  }

  /**
   * 免息
   * 使用17天，免息30天
   */
  @Test
  public void order_1_deduct_1_freeday_001_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_freeday_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_freeday_001_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_freeday_001_res.json");
  }

  /**
   * 试算结果分期成分明细验证不一致!
   * 按日计息使用365天计算-已修改
   */
  @Test
  public void order_1_deduct_1_irr_007() {
    //f8a8ba2d-5f81-456e-9dfb-277a2220a8ef
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_007_res.json");
  }

  /**
   * 订单结果分期明细提前结清手续费验证不一致!
   * 代码没有获取到资方回灌利息，
   */
  @Test
  public void order_1_deduct_1_irr_008() {
    //7bc1a586-c528-48ec-9f17-85876c2ca416
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_008_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_008.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_008_res.json");
  }


  /**
   * 返现
   * 首期已还，第二期开始全部提前结清（结清时间第一期还款日之前）
   * 返现金额0
   * 使用4天，免息30天
   */
  @Test
  public void order_1_deduct_1_rebate_irr_003() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_rebate_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_rebate_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_rebate_irr_003_res.json");
  }

}
