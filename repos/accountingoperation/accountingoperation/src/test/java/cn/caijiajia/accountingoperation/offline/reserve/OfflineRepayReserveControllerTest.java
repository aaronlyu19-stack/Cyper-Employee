package cn.caijiajia.accountingoperation.offline.reserve;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.controller.OfflineRepayReserveController;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

//import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@Ignore
public class OfflineRepayReserveControllerTest extends BaseTest {
  @Autowired
  private OfflineRepayReserveController reserveController;
  @Autowired
  private PersonasFeignClientProxy personasFeignClientProxy;
  @Mock
  private PersonasFeignClient mockPersonas;
  @Autowired
  private TnqBillClientProxy tnqBillClientProxy;
  @Mock
  private TnqBillClient tnqBillClient;

  @Test
  public void queryPlanInfoByUser(){
    mockPerson();
    mockTnqBill(respFeign());
    OrderInfoQueryByUserReq userReq = new OrderInfoQueryByUserReq();
    userReq.setPhoneNum("13611799225");
    reserveController.queryPlanInfoByUser(userReq);
  }

  //@Test
  public void offlineRepayReserveTrial(){
    TNQBillRespFeign respFeign = respFeign();
    OfflineRepayReserveTrialReq trialReq = new OfflineRepayReserveTrialReq();
    trialReq.setUid(YYZ);
    mockTnqBill(respFeign());

    List<LoanTermNewItemFeign> termList = respFeign.getLoanList().get(0).getTermList();
    List<OfflineRepayReserveTrialReq.TrialPlanInfo> data = termList.stream().map(it -> {
      OfflineRepayReserveTrialReq.TrialPlanInfo planInfo = new OfflineRepayReserveTrialReq.TrialPlanInfo();
      planInfo.setPlanNo(it.getTermId());
      planInfo.setOrderNo(respFeign.getLoanList().get(0).getBillNo());
      planInfo.setLeftAmount(tnqBillClientProxy.totalUnpaidAmt(it));
      return planInfo;
    }).collect(Collectors.toList());
    trialReq.setTrialPlanInfoList(data);
    reserveController.offlineRepayReserveTrial(trialReq);
  }

  //@Test
  public void saveReserveInfo(){
    TNQBillRespFeign respFeign = respFeign();
    mockPerson();
    mockTnqBill(respFeign());
    ReserveInfoSaveReq infoSaveReq =buildReq(respFeign);
    reserveController.saveReserveInfo(infoSaveReq);
  }


  private ReserveInfoSaveReq buildReq( TNQBillRespFeign respFeign) {
    ReserveInfoSaveReq trialReq = new ReserveInfoSaveReq();
    trialReq.setUid(YYZ);
    trialReq.setAmount(4830);
    trialReq.setRepayAmount(4830);
    LoanInfoNewItemFeign itemFeign = respFeign.getLoanList().get(0);
    trialReq.setPlanInfos(itemFeign.getTermList().stream()
    .map(it->buildPlan(itemFeign.getBillNo(),it)).collect(Collectors.toList()));
    return trialReq;
  }

  private ReservePlanInfoDto buildPlan(String orderNo,LoanTermNewItemFeign item){
    ReservePlanInfoDto dto = new ReservePlanInfoDto();
    dto.setOrderNo(orderNo);
    dto.setStageNo(Integer.parseInt(item.getTermNo()));
    dto.setPlanNo(item.getTermId());
    dto.setRepayDate(item.getPmtDueDate());
    dto.setAmount(tnqBillClientProxy.totalUnpaidAmt(item));
    dto.setRepayAmount(dto.getRepayAmount());
    return dto;
  }

  private void mockTnqBill( TNQBillRespFeign respFeign) {
    when(tnqBillClient.tnqBill(any()))
        .thenReturn(respFeign);
    tnqBillClientProxy.setTnqBillClient(tnqBillClient);
  }

  private TNQBillRespFeign respFeign(){
    TNQBillRespFeign respFeign = new TNQBillRespFeign();
    respFeign.setLoanCount(1L);
    String resp = "{\"loanList\":[{\"assetId\":\"HB-2\",\"bank\":\"CEBTRUST\",\"bankCardId\":\"85e3da5a-fc80-4158-8742-86c0b1060d3d\",\"billNo\":\"CH20200421033180\",\"businessType\":\"CASH\",\"calculationMethod\":\"AI\",\"channel\":\"HNB\",\"createdAt\":1587456462000,\"currBal\":1440119,\"cusOrderNo\":\"03511896040002\",\"cutOverDueStage\":\"M7\",\"depositBal\":0,\"exBizOrderId\":\"c9d88a30-e955-47ae-9113-ca6542df9c4b\",\"exceedStatus\":\"M7\",\"expireDate\":1603209600000,\"extOrderType\":\"NORMAL\",\"fullRefundInd\":\"\",\"fundCostIntRate\":0E-8,\"fundDepIntRate\":0.35990000,\"guaranteeFee\":0,\"interestAprRate\":0.215108822770608,\"interestRate\":0.35990000,\"interestRatePeriod\":\"Y\",\"lastPaidDate\":1624896000000,\"loanPrin\":1300000,\"loanStatus\":\"T\",\"loanTerm\":6,\"nextCycleDate\":1603209600000,\"overDueAmt\":1440119,\"overDueDate\":1589990400000,\"overDueDays\":410,\"overDueGuranteeFee\":0,\"overDueInt\":139821.00,\"overDueLateFee\":0,\"overDueMulctFee\":0,\"overDuePen\":36036.00,\"overDuePrin\":1184720,\"overDueServFee\":0,\"overDueTerm\":6,\"overDueTxnFee\":0,\"penRate\":0.00098600,\"productCd\":\"CASH\",\"productGroupCd\":\"CASH_GROUP\",\"productName\":\"现金分期\",\"productSubCd\":\"CASH_6\",\"refund\":false,\"repayMethod\":\"AI\",\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.35990000,\"schRefundAmt\":0,\"settleReduceAmount\":0,\"termList\":[{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800600\",\"termNo\":\"1\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0},{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800601\",\"termNo\":\"2\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0},{\"ageCd\":\"9\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":1000,\"schdTotAmt\":1000,\"unpaidAmt\":1000,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":200,\"schdTotAmt\":200,\"unpaidAmt\":200,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"overDueAmt\":10.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":10,\"unpaidAmt\":10,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"overDueAmt\":0.00,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":400,\"schdTotAmt\":400,\"unpaidAmt\":400,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"overDueAmt\":0,\"paidAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1587456842000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M7\",\"overDueAmt\":142708,\"overDueDays\":410,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1589990400000,\"returnDepositBal\":0,\"schdAmt\":257988.00,\"termId\":\"CH202004210331800602\",\"termNo\":\"3\",\"termStatus\":\"O\",\"updatedAt\":1625415255000,\"wavAmt\":0}],\"termNo\":3,\"totCompensateRefund\":0,\"totRefundAmt\":0,\"uid\":\"bb528624-4356-4852-a3f6-ec8db6806227\",\"unpaidAmt\":1440119,\"upaidGuarnteeFee\":0,\"updatedAt\":1625415255000,\"withdrawAmt\":1300000,\"withdrawDate\":1587398400000,\"xfrOutPrin\":0}],\"respCode\":\"S_000\"}";
    return JSON.parseObject(resp, TNQBillRespFeign.class);
  }


  private void mockPerson(){
    CustomerInfoRes resp = new CustomerInfoRes();
    resp.setName("mock user");
    resp.setMobile("13611799225");
    resp.setUid(YYZ);
    when(mockPersonas.queryCustomerInfo(any()))
        .thenReturn(resp);
    personasFeignClientProxy.setPersonasFeignClient(mockPersonas);
  }


}
