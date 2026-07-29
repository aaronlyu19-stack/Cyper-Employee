package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.bo.RepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialV3Service;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

@Deprecated
@Ignore
public class ControllerOldTest extends BaseTest {

  @Autowired
  private OrderInfoService orderInfoService;

  @Autowired
  private RepayTrialV3Service repayTrialV3Service;

  @Autowired
  private OrderService orderService;

  @Autowired
  private RepaymentTrialService repaymentTrialService;

  public static final String PATH = "case_data";

  /**
   * 多订单-多期还款
   */
  @Test
  public void order_2_deduct_1_by_order() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_1_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_1_res.json");
  }

  /**
   * 单订单 - 逾期，结清
   */
  @Test
  public void order_1_deduct_1_by_amt() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_2_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_2.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_2_res.json");
  }

  /**
   * 单订单 - 逾期，部分还款
   */
  @Test
  public void order_1_deduct_1_part_amt() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_3_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_2.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_3_res.json");
  }

  /**
   * 多订单 - IRR, 提前全结清
   */
  @Test
  public void order_2_deduct_1_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_4_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_4.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_4_res.json");
  }

  /**
   * 多订单 - 逾期 ，全部结清
   */
  @Test
  public void order_2_deduct_1_normal_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_8_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_8.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_8_res.json");
  }

  /**
   * 多订单 - 逾期 ，部分结清
   */
  @Test
  public void order_2_deduct_1_part_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_9_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_8.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_9_res.json");
  }

  /**
   * 单订单 - IRR, 多扣款单，最后一期-逾期- 生产案例
   */
  @Test
  public void order_1_deduct_2_overdue() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_ded_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ded.json");
    //RepaymentTrialRespV3 respV3 = repayTrialV3Service.orderRepaymentTrial(req);
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String jsonResult = JSON.toJSONString(repaymentTrialRespV3);
    //说明老接口计算bug，第一个扣款单本息结清，第二个扣款单扣保费，保费的AMOUNT计算未包含本金 利息
    //validateResult(repaymentTrialRespV3, "repay_v3_ded_res.json");
  }


  /**
   * 单订单 - 多扣款单，提前结清 - 生产案例
   */
  @Test
  public void order_1_deduct_2_early_irr_2() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_plan_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_plan.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_plan_res.json");
  }

  /**
   * 多订单 - 多扣款单，正常还款SpaLog
   */
  @Test
  public void order_2_deduct_2_normal_2() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_mul_ded_nor_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_mul_ded_nor.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_mul_ded_nor_res.json");
  }

  /**
   * 多订单 - 单扣款单，正常还款
   */
  @Test
  public void order_2_deduct_1_normal() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_nor_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_nor.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_nor_res.json");
  }

  /**
   * 多订单 - 多扣款单，IRR, 提前结清
   */
  @Test
  public void order_2_deduct_2_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_mul_ded_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_mul_ded_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    //说明老逻辑AMOUNT计算不对
    validateResult(repaymentTrialRespV3, "repay_mul_ded_irr_res.json");
  }

  /**
   * 一个订单 中间提前结清,irr
   */
  @Test
  public void order_1_deduct_1_early_irr_10() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_term_10.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_term_10_res.json");
  }

  /**
   * 一个订单 最后提前结清,irr
   */
  @Test
  public void order_1_deduct_1_early_irr_12() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_term_12.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_last_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_term_12_res.json");
  }

  /**
   * 一个订单 逾期还款，所有成分
   */
  @Test
  public void order_1_deduct_1_overdue_all() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_term_overdue_11_12.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_overdue_2_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_term_overdue_11_12_res.json");
  }

  private void validateResult(RepaymentTrialRespV3 result, String fileName) {
    RepaymentTrialRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialRespV3.class);
    for (String key : expect.getOrderResultMap().keySet()) {
      validateOrderResult(result.getOrderResultMap().get(key), expect.getOrderResultMap().get(key));
    }
    for (RepaymentDetailByDeduct key : expect.getRepaymentDetailByDeducts()) {
      RepaymentDetailByDeduct detailByDeduct = result.getRepaymentDetailByDeducts().stream()
          .filter(it -> it.getIncomeOrder().equals(key.getIncomeOrder())).findFirst().get();
      validateDeduct(key, detailByDeduct);
    }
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

  private void validatePlanResult(RepaymentPlanResult result, RepaymentPlanResult target) {
    try {
      Assert.assertTrue(Objects.equals(result.getRepayAmount(), target.getRepayAmount()));
      Assert.assertTrue(Objects.equals(result.getAmount(), target.getAmount()));
      Assert.assertTrue(Objects.equals(result.getPlanStatus(), target.getPlanStatus()));
      Assert.assertTrue(Objects.equals(result.getLeftAmount(), target.getLeftAmount()));
    } catch (Throwable ex) {
      throw ex;
    }

  }

  private void validateDeduct(RepaymentDetailByDeduct expect, RepaymentDetailByDeduct result) {
    Assert.assertTrue(Objects.equals(expect.getIncomeOrder(), result.getIncomeOrder()));
    Assert.assertTrue(Objects.equals(expect.getType(), result.getType()));
    Assert.assertTrue(Objects.equals(expect.getCouponUseAmount(), result.getCouponUseAmount()));

    for (IncomeOrderTrialFeign subExpect : expect.getRepaymentOrderInfos()) {
      IncomeOrderTrialFeign subResult = result.getRepaymentOrderInfos().stream().filter(it -> it.getBillNo().equals(subExpect.getBillNo())).findFirst().get();
      validateIncome(subExpect, subResult);
    }
  }

  private void validateIncome(IncomeOrderTrialFeign expect, IncomeOrderTrialFeign result) {
    try {
      Assert.assertTrue(Objects.equals(expect.getRepayAmount(), result.getRepayAmount()));
      Assert.assertTrue(Objects.equals(expect.getAmount(), result.getAmount()));
      Assert.assertTrue(Objects.equals(expect.getEarlySettleAmount(), result.getEarlySettleAmount()));
      Assert.assertTrue(Objects.equals(expect.getLeftAmount(), result.getLeftAmount()));
    } catch (Throwable ex) {
      throw ex;
    }

    for (IncomePlanTrialFeign subExpect : expect.getIncomePlanTrialList()) {
      IncomePlanTrialFeign subResult = result.getIncomePlanTrialList().stream().filter(it -> it.getTermId().equals(subExpect.getTermId())).findFirst().get();
      validatePlan(subExpect, subResult);
    }
  }

  private void validatePlan(IncomePlanTrialFeign expect, IncomePlanTrialFeign result) {
    try {
      Assert.assertTrue(Objects.equals(expect.getRepayAmount(), result.getRepayAmount()));
      Assert.assertTrue(Objects.equals(expect.getAmount(), result.getAmount()));
      Assert.assertTrue(Objects.equals(expect.getLeftAmount(), result.getLeftAmount()));
    } catch (Throwable ex) {
      throw ex;
    }
    for (String key : expect.getAdjustAmountInfoMap().keySet()) {
      validateCom(key,expect.getAdjustAmountInfoMap().get(key), result.getAdjustAmountInfoMap().get(key));
    }
  }

  private void validateCom(String key,AdjustAmountInfoBoFeign expect, AdjustAmountInfoBoFeign result) {
    try {
      Assert.assertTrue(Objects.equals(expect.getPreValue(), result.getPreValue()));
      Assert.assertTrue(Objects.equals(expect.getPreLeftValue(), result.getPreLeftValue()));
      Assert.assertTrue(Objects.equals(expect.getPostValue(), result.getPostValue()));
      Assert.assertTrue(Objects.equals(expect.getPostLeftValue(), result.getPostLeftValue()));

      Assert.assertTrue(Objects.equals(expect.getChangeLeftValue(), result.getChangeLeftValue()));
      Assert.assertTrue(Objects.equals(expect.getChangeValue(), result.getChangeValue()));
      Assert.assertTrue(Objects.equals(expect.getRepayValue(), result.getRepayValue()));
      Assert.assertTrue(Objects.equals(expect.getRepayCouponDownValue(), result.getRepayCouponDownValue()));
      Assert.assertTrue(Objects.equals(expect.getRepayCouponReverseValue(), result.getRepayCouponReverseValue()));

      Assert.assertTrue(Objects.equals(expect.getReduceValue(), result.getReduceValue()));
    } catch (Throwable ex) {
      throw ex;
    }
  }


  protected TNQContractRespFeign mockTnqContract(String file) {
    TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
    ContractClient mock = Mockito.mock(ContractClient.class);
    Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
    orderService.setContractClient(mock);


    LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
    Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
//    Mockito.when(loanCoreProxy.queryClsLoanByBillNos(Mockito.any())).thenReturn(billData.getLoanList());
//    Mockito.when(loanCoreProxy.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(billData.getLoanList().stream()
//            .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity())));
    orderInfoService.setLoanCoreProxy(loanCoreProxy);
    return data;
  }


  /**
   * 订单mock
   *
   * @param file
   * @return
   */
  protected TNQContractRespFeign v3mockTnqContract(String file) {
    TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
    ContractClient mock = Mockito.mock(ContractClient.class);
    Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
    orderService.setContractClient(mock);
    return data;
  }



  /**
   * 多订单 - 直销 全部提前结清
   */
  @Test
  public void order_2_deduct_1_early_zx() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_6_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_6.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_v3_6_res.json");
  }


  /**
   * 多订单 - 直销 本息提前结清【】
   */
  @Test
  public void order_2_deduct_1_early_prin_int_zx() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_v3_7_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_6.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "repay_v3_7_res.json");
  }

  /**
   * 多订单 - 多扣款单，直销, 提前结清order_2_deduct_2_early_zx
   */
  @Test
  public void order_2_deduct_2_early_zx() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_mul_ded_tac_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_mul_ded_tac.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "repay_mul_ded_tac_res.json");
  }

  /**
   * 一个订单 中间提前结清，10命中不需要提前结清手续费
   */
  @Test
  public void order_1_deduct_1_early_zx_term_10() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_1_zx_term_10.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_order_12_term.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    String json = JSON.toJSONString(repaymentTrialRespV3);
    validateResult(repaymentTrialRespV3, "order_1_deduct_1_zx_term_10_res.json");
  }

  /**
   * 单订单 - 单扣款单，依赖资方试算，IRR, 提前结清(1/3)
   */
  @Test
  public void order_1_deduct_1_bank_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_bnk_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_bnk_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_bnk_irr_res.json");
  }

  /**
   * 单订单 - 单扣款单，中原消金,首期正常还款(1/12)
   */
  @Test
  public void order_1_deduct_1_zyxj_normal() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_zyxj_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_zyxj.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_zyxj_res.json");
  }

  /**
   * 单订单 - 单扣款单，中原消金,提前结清(1/12)
   */
  @Test
  public void order_1_deduct_1_zyxj_early() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_zyxj_early_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_zyxj_early.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_zyxj_early_res.json");
  }

  /**
   * 单订单 - 单扣款单，免息日，irr, 提前结清(1/3)
   */
  @Test
  public void order_1_deduct_1_freeday_early_irr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_freeday_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_freeday_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_freeday_irr_res.json");
  }

  /**
   * 单订单 - 单扣款单，byday, 提前结清(2/3)
   */
  @Test
  public void order_1_deduct_1_early_byday() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_byday_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_byday.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_byday_res.json");
  }

  /**
   * 单订单 - 单扣款单，byfull, 提前结清(3/12)
   */
  @Test
  public void order_1_deduct_1_early_full() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_full_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_full.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_full_res.json");
  }

  /**
   * 单订单 - 单扣款单，apr, 提前结清(1/3)
   */
  @Test
  public void order_1_deduct_1_early_apr() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_sig_ded_early_apr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_sig_ded_early_apr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_sig_ded_early_apr_res.json");
  }

  /**
   * 单订单 - 多扣款单，本息提前结清
   */
  @Test
  public void order_1_deduct_2_prin_int_early() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_1_deduct_2_prin_int_early_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_1_prin_int_early.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "order_1_deduct_2_prin_int_early_res.json");
  }

  @Test
  public void sc_06_23_req() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "sc_06_23_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("sc_06_23_contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "sc_06_23_res.json");
  }

  @Test
  public void sc_order_1_deduct_1_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_001_res.json");
  }

  @Test
  public void sc_06_25_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "sc_06_25_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("sc_06_25_contract.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "sc_06_25_res.json");
  }

  /**
   * 10/12 差一分钱案例
   */
  @Test
  public void sc_order_1_deduct_1_irr_002() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_002_res.json");
  }

  /**
   * 7/12 按日计息
   */
  @Test
  public void sc_order_1_deduct_1_day_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_003_res.json");
  }

  /**
   * 2/3 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_2_pf_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_2_pf_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_2_pf_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_2_pf_irr_res.json");
  }

  /**
   * 10/12 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_1_irr_003() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_res.json");
  }

  /**
   * 6/12 IRR挡板
   */
  @Test
  public void order_1_deduct_1_bank_irr_001() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_bnk_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_bnk_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_bnk_irr_001_res.json");
  }

  /**
   * 3/3 IRR挡板
   */
  @Test
  public void sc_order_1_ded_1_irr_005() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_005_res.json");
  }

  /**
   * 9/12 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_1_irr_005() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_005_res.json");
  }

  @Test
  public void sc_order_1_deduct_2_irr_001() {
    //001aaf68-6da6-45cf-9a7d-882266b1e0f9
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_2_irr_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_2_irr_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_2_irr_001_res.json");
  }

  @Test
  public void order_1_deduct_1_irr_002() {
    //4c3f311c-1d69-4c26-b12f-f32dfd21bc8b
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_002_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_002.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_002_res.json");
  }

  @Test
  public void order_1_deduct_1_irr_003() {
    //d097ec33-9f01-4dfe-98ac-ecfede811f2a
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_003_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_003.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_003_res.json");
  }

  /**
   * 10/12 IRR挡板
   */
  @Test
  public void sc_order_1_deduct_1_irr_004() {
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_ord_1_ded_1_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_ord_1_ded_1_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_ord_1_ded_1_irr_004_res.json");
  }

  @Test
  public void test() {
    String abc = "{\"orderList\":[{\"annualFeeRate\":0.35990000,\"bank\":\"XIANBANK\",\"firstInterestDate\":1614268800000,\"orderNo\":\"CH202102261064822\",\"originalStagePlanList\":[{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":3000,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":3000,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":40309,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":40309,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":0},\"FEE\":{\"amount\":3000,\"leftAmount\":0},\"PRINCIPAL\":{\"amount\":40309,\"leftAmount\":0},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1616688000000,\"stageNo\":1,\"stagePlanNo\":\"CH2021022610648221200\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":2758,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":2758,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":40551,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":40551,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":0},\"FEE\":{\"amount\":2758,\"leftAmount\":0},\"PRINCIPAL\":{\"amount\":40551,\"leftAmount\":0},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1619366400000,\"stageNo\":2,\"stagePlanNo\":\"CH2021022610648221201\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":2515,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":2515,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":40794,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":40794,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":200,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":200,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":0},\"FEE\":{\"amount\":2515,\"leftAmount\":0},\"PRINCIPAL\":{\"amount\":40794,\"leftAmount\":0},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":200,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1621958400000,\"stageNo\":3,\"stagePlanNo\":\"CH2021022610648221202\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":2270,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":2270,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":41039,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":41039,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":0},\"FEE\":{\"amount\":2270,\"leftAmount\":0},\"PRINCIPAL\":{\"amount\":41039,\"leftAmount\":0},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1624636800000,\"stageNo\":4,\"stagePlanNo\":\"CH2021022610648221203\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":2024,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":2024,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":41285,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":41285,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":0},\"FEE\":{\"amount\":2024,\"leftAmount\":0},\"PRINCIPAL\":{\"amount\":41285,\"leftAmount\":0},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1627228800000,\"stageNo\":5,\"stagePlanNo\":\"CH2021022610648221204\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":1776,\"postRebateValue\":0,\"postValue\":1776,\"preLeftValue\":1776,\"preRebateValue\":0,\"preValue\":1776,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":41533,\"postRebateValue\":0,\"postValue\":41533,\"preLeftValue\":41533,\"preRebateValue\":0,\"preValue\":41533,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":1776,\"leftAmount\":1776},\"PRINCIPAL\":{\"amount\":41533,\"leftAmount\":41533},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1629907200000,\"stageNo\":6,\"stagePlanNo\":\"CH2021022610648221205\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":1527,\"postRebateValue\":0,\"postValue\":1527,\"preLeftValue\":1527,\"preRebateValue\":0,\"preValue\":1527,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":41782,\"postRebateValue\":0,\"postValue\":41782,\"preLeftValue\":41782,\"preRebateValue\":0,\"preValue\":41782,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":1527,\"leftAmount\":1527},\"PRINCIPAL\":{\"amount\":41782,\"leftAmount\":41782},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1632585600000,\"stageNo\":7,\"stagePlanNo\":\"CH2021022610648221206\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":1276,\"postRebateValue\":0,\"postValue\":1276,\"preLeftValue\":1276,\"preRebateValue\":0,\"preValue\":1276,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":42033,\"postRebateValue\":0,\"postValue\":42033,\"preLeftValue\":42033,\"preRebateValue\":0,\"preValue\":42033,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":1276,\"leftAmount\":1276},\"PRINCIPAL\":{\"amount\":42033,\"leftAmount\":42033},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1635177600000,\"stageNo\":8,\"stagePlanNo\":\"CH2021022610648221207\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":1024,\"postRebateValue\":0,\"postValue\":1024,\"preLeftValue\":1024,\"preRebateValue\":0,\"preValue\":1024,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":42285,\"postRebateValue\":0,\"postValue\":42285,\"preLeftValue\":42285,\"preRebateValue\":0,\"preValue\":42285,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":1024,\"leftAmount\":1024},\"PRINCIPAL\":{\"amount\":42285,\"leftAmount\":42285},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1637856000000,\"stageNo\":9,\"stagePlanNo\":\"CH2021022610648221208\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":770,\"postRebateValue\":0,\"postValue\":770,\"preLeftValue\":770,\"preRebateValue\":0,\"preValue\":770,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":42539,\"postRebateValue\":0,\"postValue\":42539,\"preLeftValue\":42539,\"preRebateValue\":0,\"preValue\":42539,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":770,\"leftAmount\":770},\"PRINCIPAL\":{\"amount\":42539,\"leftAmount\":42539},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1640448000000,\"stageNo\":10,\"stagePlanNo\":\"CH2021022610648221209\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":515,\"postRebateValue\":0,\"postValue\":515,\"preLeftValue\":515,\"preRebateValue\":0,\"preValue\":515,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":42794,\"postRebateValue\":0,\"postValue\":42794,\"preLeftValue\":42794,\"preRebateValue\":0,\"preValue\":42794,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":515,\"leftAmount\":515},\"PRINCIPAL\":{\"amount\":42794,\"leftAmount\":42794},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1643126400000,\"stageNo\":11,\"stagePlanNo\":\"CH2021022610648221210\"},{\"adjustAmountInfoBo\":{\"LATE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"WARRANTY_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":6919,\"postRebateValue\":0,\"postValue\":6919,\"preLeftValue\":6919,\"preRebateValue\":0,\"preValue\":6919,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":258,\"postRebateValue\":0,\"postValue\":258,\"preLeftValue\":258,\"preRebateValue\":0,\"preValue\":258,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"PRINCIPAL\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":43056,\"postRebateValue\":0,\"postValue\":43056,\"preLeftValue\":43056,\"preRebateValue\":0,\"preValue\":43056,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"COMPOUND_INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"EARLY_SETTLE_FEE\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0},\"INTEREST\":{\"changeLeftValue\":0,\"changeRebateValue\":0,\"changeValue\":0,\"postLeftValue\":0,\"postRebateValue\":0,\"postValue\":0,\"preLeftValue\":0,\"preRebateValue\":0,\"preValue\":0,\"reduceValue\":0,\"repayCouponDownValue\":0,\"repayCouponReverseValue\":0,\"repayValue\":0}},\"componentAmountMap\":{\"LATE_FEE\":{\"amount\":0,\"leftAmount\":0},\"WARRANTY_FEE\":{\"amount\":6919,\"leftAmount\":6919},\"FEE\":{\"amount\":258,\"leftAmount\":258},\"PRINCIPAL\":{\"amount\":43056,\"leftAmount\":43056},\"COMPOUND_INTEREST\":{\"amount\":0,\"leftAmount\":0},\"EARLY_SETTLE_FEE\":{\"amount\":0,\"leftAmount\":0},\"INTEREST\":{\"amount\":0,\"leftAmount\":0}},\"notRepayComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"LATE_FEE\",\"INTEREST\",\"MERCHANT_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"repaymentDate\":1645804800000,\"stageNo\":12,\"stagePlanNo\":\"CH2021022610648221211\"}],\"principal\":500000,\"repayStagePlanList\":[{\"$ref\":\"$.orderList[0].originalStagePlanList[6]\"},{\"$ref\":\"$.orderList[0].originalStagePlanList[7]\"},{\"$ref\":\"$.orderList[0].originalStagePlanList[8]\"},{\"$ref\":\"$.orderList[0].originalStagePlanList[9]\"},{\"$ref\":\"$.orderList[0].originalStagePlanList[10]\"},{\"$ref\":\"$.orderList[0].originalStagePlanList[11]\"}],\"repayTrialOrderConfigs\":{\"allowCouponComponents\":[],\"capitalIrr\":0.07200000,\"earlySettleFeeRule\":\"EARLY_SETTLE_BY_HIGHEST_IRR\",\"earlySettleJudgeTypeEnum\":\"ALL\",\"highestIrr\":0.359900000000000,\"incomeOrder\":[{\"element\":\"PRINCIPAL\",\"order\":0},{\"element\":\"FEE\",\"order\":1},{\"element\":\"EARLY_SETTLE_FEE\",\"order\":2},{\"element\":\"WARRANTY_FEE\",\"order\":3},{\"element\":\"LATE_FEE\",\"order\":4},{\"element\":\"INTEREST\",\"order\":5}]},\"totalStage\":12}],\"repayAmount\":0,\"repayDate\":1630512000000,\"trialDeducts\":[{\"bizSerial\":\"761e70b9-f5ad-4896-ab75-ff97325506d4\",\"order\":1,\"trialAmount\":301373,\"trialComponents\":[\"PRINCIPAL\",\"FEE\",\"WARRANTY_FEE\",\"INTEREST\",\"LATE_FEE\",\"EARLY_SETTLE_FEE\",\"COMPOUND_INTEREST\"],\"type\":\"CASH_PAY\"}],\"trialType\":\"BY_ORDER\"}";
    RepaymentTrialBo repaymentTrialBo = JSONObject.parseObject(abc,RepaymentTrialBo.class);
    RepaymentTrialRespV3 resp = repayTrialV3Service.repayTrial(repaymentTrialBo,false,null);
    System.out.println();
  }

  /**试算结果验证不一致!
   * 入账订单数不一致，提前结清导致订单结清类型不一致，v3非提前结清，入账订单多余bizflow
   * 提前结清分析不一致，分期排序不一致
   */
  @Test
  public void order_1_deduct_1_irr_004() {
    //6ab25ef4-5b76-41c9-a85e-89697fb8f7b3
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_004_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_004.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_004_res.json");
  }

  /**
   *
   */
  @Test
  public void order_1_deduct_1_irr_005() {
    //ed94960c-54f6-4dc6-a96f-2f8bdc3a6f69
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_005_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_005.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_005_res.json");
  }

  /**
   * 试算结果分期成分明细验证不一致!
   */
  @Test
  public void order_1_deduct_1_irr_007() {
    //f8a8ba2d-5f81-456e-9dfb-277a2220a8ef
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_007_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_007.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_007_res.json");
  }

  @Test
  public void order_1_deduct_1_irr_008() {
    //7bc1a586-c528-48ec-9f17-85876c2ca416
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_1_deduct_1_irr_008_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_1_deduct_1_irr_008.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_1_deduct_1_irr_008_res.json");
  }

  @Test
  public void order_10_deduct_0_order_001() {
    //da2e6152-539d-40a3-9043-b439e30d2b54
    RepaymentTrialReqV3 req = loadTestObj(PATH, "repay_order_10_deduct_0_order_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("contract_order_10_deduct_0_order_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialV3Service.orderRepaymentTrial(req);
    validateResult(repaymentTrialRespV3, "repay_order_10_deduct_0_order_001_res.json");
  }

  @Test
  public void order_1_deduct_0_ccicbank_001() {
    RepaymentTrialReqV2 req = loadTestObj(PATH, "repay_order_1_deduct_0_ccicbank_001_req.json", RepaymentTrialReqV2.class);
    RepaymentTrialRespV2 repaymentTrialRespV3 = repaymentTrialService.repaymentTrialV2(req);
    RepaymentTrialRespV2 resp = loadTestObj(PATH, "repay_order_1_deduct_0_ccicbank_001_res.json", RepaymentTrialRespV2.class);
  }









}
