package cn.caijiajia.accountingoperation.offline.reserve;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustReserveOrderInfoBo;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.AccountAdjustReserveCommitReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.controller.AccountAdjustReserveController;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.repayreserve.AccountAdjustApplyService;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.*;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

//import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@Ignore
public class AccountAdjustReserveControllerTest extends BaseTest {
  @Autowired
  private AccountAdjustReserveController reserveController;
  @Autowired
  private TnqBillClientProxy tnqBillClientProxy;
  @Mock
  private TnqBillClient tnqBillClient;
  @Autowired
  private AccountAdjustService accountAdjustService;
  @Autowired
  private PersonasFeignClientProxy personasFeignClientProxy;
  @Mock
  private PersonasFeignClient mockPersonas;
  @Autowired
  private AccountAdjustApplyService accountAdjustApplyService;
  @Autowired
  private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

  @Test
  public void reserveAccountAdjustTrial() {
    ParameterThreadLocal.setUid(YYZ);
    mockPerson();
    TNQBillRespFeign respFeign = respFeign();
    mockTnqBill(respFeign);

    ReserveAccountAdjustTrialReq trialReq = buildReq();
    AdjustOrderCalculateResp calculateResp = reserveController.reserveAccountAdjustTrial(trialReq);

    Map<String, PlanInfo> map = calculateResp.getPlanInfos().stream().collect(Collectors.toMap(it -> it.getStagePlanNo(), Function.identity()));
    List<AccountAdjustPlanInfoDto> plans = buildPlan(respFeign.getLoanList().get(0).getTermList(),map);
    AccountAdjustReserveCommitReq commitReq = buildCommitReq(trialReq,plans);
    reserveController.accountAdjustReserveCommit(commitReq);
    System.out.println("");
  }

  @Test
  public void reserveAccountAdjustTrialError() {
    try {
      ParameterThreadLocal.setUid(YYZ);
      mockPerson();
      TNQBillRespFeign respFeign = respFeign();
      mockTnqBill(respFeign);

      ReserveAccountAdjustTrialReq trialReq = buildReq();
      trialReq.setTotalAmount(1831);
      AdjustOrderCalculateResp calculateResp = reserveController.reserveAccountAdjustTrial(trialReq);
    }catch (HttpClientException ex){
      Assert.assertTrue(ex.getErrorResponse().getMessage().startsWith("计划调整金额不正确"));
    }
  }

  @Test
  public void accountAdjustApplyService(){
    OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo("HKYY2021070600001");
    OfflineRepayReserveProcess process = new OfflineRepayReserveProcess();
    process.setReserveNo(repayDetail.getReserveNo());
    OfflineRepayReserveContext context = new OfflineRepayReserveContext(process,repayDetail);
    accountAdjustApplyService.applyAdjust(context);
  }

  private List<AccountAdjustPlanInfoDto> buildPlan(List<LoanTermNewItemFeign> terms,
                                                   Map<String, PlanInfo> map ) {
    List<AccountAdjustPlanInfoDto> result = Lists.newArrayList();
    for (LoanTermNewItemFeign item : terms) {
      AccountAdjustPlanInfoDto infoDto = new AccountAdjustPlanInfoDto();
      infoDto.setStagePlanNo(item.getTermId());
      infoDto.setExceedStatus(item.getExceedStatus());
      List<AccountAdjustPlanInfoDto.AdjustComponentInfo> infos = item.getBnpList().stream()
          .map(it->adjustComponentInfo(it,map.get(item.getTermId()))).filter(it->it != null).collect(Collectors.toList());
      infoDto.setAdjustComponentInfos(infos);
      result.add(infoDto);
    }
    return result;
  }

  private AccountAdjustPlanInfoDto.AdjustComponentInfo adjustComponentInfo(LoanBnpNewItemFeign feign,
                                                                           PlanInfo planInfo){
    ComponentsEnum convert = convert(BnpTypeEnum.valueOf(feign.getBnpType()));
    if(convert != null) {
      AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
      componentInfo.setComponents(convert);
      componentInfo.setLeftAmount(feign.getUnpaidAmt().intValue());
      componentInfo.setAfterLeftAmount(componentInfo.getLeftAmount());

      Optional<AdjustComponentDetail> opt = planInfo.getAdjustComponentDetails().stream().filter(it -> it.getComponents().equals(componentInfo.getComponents()))
          .findFirst();
      if (opt.isPresent()) {
        componentInfo.setAfterLeftAmount(componentInfo.getLeftAmount() - opt.get().getAmount());
      }
      return componentInfo;
    }
    return null;
  }


  private AccountAdjustReserveCommitReq buildCommitReq(ReserveAccountAdjustTrialReq trialReq,
                                                       List<AccountAdjustPlanInfoDto> plans){
    AccountAdjustReserveCommitReq adjustReserveCommitReq = JSON.parseObject(JSON.toJSONString(trialReq), AccountAdjustReserveCommitReq.class);
    adjustReserveCommitReq.setAdjustType("");
    List<AccountAdjustReserveOrderInfoBo> orderInfos = new ArrayList<>();
    AccountAdjustReserveOrderInfoBo orderInfoBo = new AccountAdjustReserveOrderInfoBo();
    orderInfoBo.setPlanInfos(plans);

    orderInfoBo.setTotalLeftPrincipal(3000);
    orderInfoBo.setTotalAdjustAfterFee(trialReq.getTotalLeftFee());
    orderInfoBo.setTotalAdjustAfterWarrantyFee(trialReq.getTotalLeftWarrantyFee() - 70);
    orderInfoBo.setTotalAdjustAfterEarlySettle(trialReq.getTotalLeftEarlySettle());
    orderInfoBo.setTotalAdjustAfterInterest(trialReq.getTotalLeftInterest()-30);
    orderInfoBo.setTotalAdjustAfterLateFee(trialReq.getTotalLeftLateFee());
    orderInfos.add(orderInfoBo);
    adjustReserveCommitReq.setOrderInfos(orderInfos);
    return adjustReserveCommitReq;
  }

  private BnpTypeEnum convert(ComponentsEnum componentsEnum){
    switch (componentsEnum){
      case PRINCIPAL: return BnpTypeEnum.PRINCIPAL;
      case FEE: return BnpTypeEnum.INTEREST;
      case WARRANTY_FEE : return BnpTypeEnum.GUARANTEE_FEE;
      case INTEREST: return BnpTypeEnum.PENALTY;
      case LATE_FEE: return BnpTypeEnum.LATE_FEE;
      case EARLY_SETTLE_FEE : return BnpTypeEnum.ADV_SETTLE_FEE;
      default: return null;
    }
  }

  private ComponentsEnum convert(BnpTypeEnum componentsEnum){
    switch (componentsEnum){
      case PRINCIPAL: return ComponentsEnum.PRINCIPAL;
      case INTEREST: return ComponentsEnum.FEE;
      case GUARANTEE_FEE : return ComponentsEnum.WARRANTY_FEE;
      case PENALTY: return ComponentsEnum.INTEREST;
      case LATE_FEE: return ComponentsEnum.LATE_FEE;
      case ADV_SETTLE_FEE : return ComponentsEnum.EARLY_SETTLE_FEE;
      default: return null;
    }
  }



  private ReserveAccountAdjustTrialReq buildReq() {
    ReserveAccountAdjustTrialReq trialReq = new ReserveAccountAdjustTrialReq();
    trialReq.setStageOrderNo("CH20200421033180");
    trialReq.setAdjustReason(reasons.get(0));
    trialReq.setAdjustDirection(AccountAdjustOrderDirectionEnum.DOWN.name());
    trialReq.setTotalAmount(100);
//    trialReq.∑setTotalLeftFee(600);
    trialReq.setTotalLeftWarrantyFee(1200);
    trialReq.setTotalLeftInterest(30);
    trialReq.setTotalLeftLateFee(0);
    trialReq.setTotalLeftEarlySettle(0);

    return trialReq;
  }

  private void mockTnqBill( TNQBillRespFeign respFeign) {
   when(tnqBillClient.tnqBill(any()))
        .thenReturn(respFeign);
    tnqBillClientProxy.setTnqBillClient(tnqBillClient);
    accountAdjustService.setTnqBillClient(tnqBillClient);
  }

  private TNQBillRespFeign respFeign(){
    TNQBillRespFeign respFeign = new TNQBillRespFeign();
    respFeign.setLoanCount(1L);
    String resp = "{\"loanList\":[{\"assetId\":\"HB-2\",\"bank\":\"CEBTRUST\",\"bankCardId\":\"85e3da5a-fc80-4158-8742-86c0b1060d3d\",\"billNo\":\"CH20200421033180\",\"businessType\":\"CASH\",\"calculationMethod\":\"AI\",\"channel\":\"HNB\",\"createdAt\":1587456462000,\"currBal\":1440119,\"cusOrderNo\":\"03511896040002\",\"cutOverDueStage\":\"M7\",\"depositBal\":0,\"exBizOrderId\":\"c9d88a30-e955-47ae-9113-ca6542df9c4b\",\"exceedStatus\":\"M7\",\"expireDate\":1603209600000,\"extOrderType\":\"NORMAL\",\"fullRefundInd\":\"\",\"fundCostIntRate\":0E-8,\"fundDepIntRate\":0.35990000,\"guaranteeFee\":0,\"interestAprRate\":0.215108822770608,\"interestRate\":0.35990000,\"interestRatePeriod\":\"Y\",\"lastPaidDate\":1624896000000,\"loanPrin\":1300000,\"loanStatus\":\"T\",\"loanTerm\":6,\"nextCycleDate\":1603209600000,\"overDueAmt\":1440119,\"overDueDate\":1589990400000,\"overDueDays\":410,\"overDueGuranteeFee\":0,\"overDueInt\":139821.00,\"overDueLateFee\":0,\"overDueMulctFee\":0,\"overDuePen\":36036.00,\"overDuePrin\":1184720,\"overDueServFee\":0,\"overDueTerm\":6,\"overDueTxnFee\":0,\"penRate\":0.00098600,\"productCd\":\"CASH\",\"productGroupCd\":\"CASH_GROUP\",\"productName\":\"现金分期\",\"productSubCd\":\"CASH_6\",\"refund\":false,\"repayMethod\":\"AI\",\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.35990000,\"schRefundAmt\":0,\"settleReduceAmount\":0,\"termList\":[{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800600\",\"termNo\":\"1\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0},{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800601\",\"termNo\":\"2\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0},{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800602\",\"termNo\":\"3\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0}],\"termNo\":3,\"totCompensateRefund\":0,\"totRefundAmt\":0,\"uid\":\"bb528624-4356-4852-a3f6-ec8db6806227\",\"unpaidAmt\":1440119,\"upaidGuarnteeFee\":0,\"updatedAt\":1625415255000,\"withdrawAmt\":1300000,\"withdrawDate\":1587398400000,\"xfrOutPrin\":0}],\"respCode\":\"S_000\"}";
    return JSON.parseObject(resp, TNQBillRespFeign.class);
  }

  private void mockPerson(){
    UserApplyInfoResp resp = new UserApplyInfoResp();
    resp.setName("mock user");
    resp.setMobile("13611799225");
    when(mockPersonas.getUserApplyInfo(any()))
        .thenReturn(Lists.newArrayList(resp));
    personasFeignClientProxy.setPersonasFeignClient(mockPersonas);
  }

  @Test
  public void test(){
    ReserveInfoSaveReq saveReq = new ReserveInfoSaveReq();
    saveReq.setAmount(100);
    saveReq.setUid("a7e1c959-01f9-49cf-b27e-ec10465a22f3");
    saveReq.setAmount(100);
    saveReq.setPlanInfos(Lists.newArrayList());

    ReservePlanInfoDto infoDto = new ReservePlanInfoDto();
    infoDto.setRepayDate(new Date());
    infoDto.setOrderNo("");
    infoDto.setPlanNo("");
    infoDto.setStageNo(1);
    infoDto.setRepayAmount(100);
    infoDto.setAmount(100);
    saveReq.getPlanInfos().add(infoDto);

    System.out.println(JSON.toJSONString(infoDto));
  }

}
