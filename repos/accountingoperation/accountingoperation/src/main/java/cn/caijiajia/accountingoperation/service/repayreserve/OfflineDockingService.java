package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OfflineDockingService {
  @Autowired
  private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
  @Autowired
  private TnqBillClientProxy tnqBillClientProxy;

  public RepayReq buildDockingRepay(String offlineRepaySerial,
                                    OfflineRepayOrderInfoBo stagePlan,
                                    LoanInfoNewItemFeign loan) {

    Map<String, LoanTermNewItemFeign> map = tnqBillClientProxy.planNoMap(loan);
    LoanTermNewItemFeign term = map.get(stagePlan.getStagePlanNo());
    Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap = tnqBillClientProxy.bnpMap(term);
    String bizSerial = UUID.randomUUID().toString();

    Integer beginStage = Integer.parseInt(term.getTermNo());

    List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
    int leftAmount = tnqBillClientProxy.totalUnpaidAmt(term);
    int warrant = tnqBillClientProxy.unpaidAmt(bnpMap, BnpTypeEnum.GUARANTEE_FEE);
    if (loan.getBank().equalsIgnoreCase(BankEnum.HAIER.name())) {
      leftAmount = leftAmount - warrant;

    }
    planBoList.add(buildStagePlanBo(beginStage,leftAmount,loan,bnpMap));
    log.info("buildDockingRepay process {} {}  leftAmount={} warrantyFee={} ", offlineRepaySerial, stagePlan.getStagePlanNo(), leftAmount, warrant);
    JSONObject ext = new JSONObject();
    ext.put("beginStage", beginStage);
    ext.put("offlineTransSerialNo", offlineRepaySerial);
    return RepayReq.builder()
        .bank(loan.getBank())
        .bizSerial(bizSerial)
        .orderNo(loan.getBillNo())
        .repayTotal(leftAmount)
        .repayTypeEnum(RepayTypeEnum.OFFLINE)
        .stagePlans(planBoList)
        .uid(loan.getUid())
        .waitResult(true)
        .ext(ext)
        .build();
  }


  public RepayReq buildDockingRepayEarly(String offlineRepaySerial,
                                         List<OfflineRepayOrderInfoBo> infoBos,
                                         LoanInfoNewItemFeign loan) {
    List<String> planNos = infoBos.stream().map(it -> it.getStagePlanNo()).collect(Collectors.toList());
    String bizSerial = UUID.randomUUID().toString();
    Map<String, LoanTermNewItemFeign> map = tnqBillClientProxy.planNoMap(loan);
    List<LoanTermNewItemFeign> repayTerms = loan.getTermList().stream().filter(it -> planNos.contains(it.getTermId())).collect(Collectors.toList());


    List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
    for (OfflineRepayOrderInfoBo infoBo : infoBos) {
      String stagePlanNo = infoBo.getStagePlanNo();
      LoanTermNewItemFeign term = map.get(stagePlanNo);
      int leftAmount = tnqBillClientProxy.totalUnpaidAmt(term);
      Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap = tnqBillClientProxy.bnpMap(term);
      planBoList.add(buildStagePlanBo(Integer.parseInt(term.getTermNo()),leftAmount,loan,bnpMap));
    }
    Integer beginStage = repayTerms.stream().mapToInt(it -> Integer.parseInt(it.getTermNo())).min().getAsInt();
    JSONObject ext = new JSONObject();
    ext.put("beginStage", beginStage);
    ext.put("offlineTransSerialNo", offlineRepaySerial);

    Integer total = infoBos.stream().mapToInt(it -> IntegerUtil.nullToZeroInt(it.getAmount())).sum();
    //提前结清手续费
    Integer earlySettleDamages = infoBos.stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getEarlySettleFee())).sum();
    // 用户按日计息应还利息
    Integer earlySettleInterest = infoBos.stream().mapToInt(it -> IntegerUtil.nullToZeroInt(it.getFee())).sum();

    if (loan.getBank().equalsIgnoreCase(BankEnum.HAIER.name())) {
      Integer warrantyFee = infoBos.stream().mapToInt(it -> IntegerUtil.nullToZeroInt(it.getWarrantyFee())).sum();
      total = total - warrantyFee - earlySettleDamages;
      log.info("buildDockingRepayEarly process {} size={} repayTotal={} earlySettleInterest={} earlySettleDamages={} warrantyFee={}",
          offlineRepaySerial, planBoList.size(), total, earlySettleInterest, earlySettleDamages, warrantyFee);
    }

    log.info("buildDockingRepayEarly process {} size={} repayTotal={} earlySettleInterest={} earlySettleDamages={}",
        offlineRepaySerial, planBoList.size(), total, earlySettleInterest, earlySettleDamages);
    return RepayReq.builder()
        .bank(loan.getBank())
        .bizSerial(bizSerial)
        .orderNo(loan.getBillNo())
        .repayTotal(total)
        .repayTypeEnum(RepayTypeEnum.OFFLINE)
        .stagePlans(planBoList)
        .uid(loan.getUid())
        .waitResult(true)
        .earlySettleDamages(earlySettleDamages)
        .earlySettleInterest(earlySettleInterest)
        .ext(ext)
        .build();
  }


  private RepayReq.StagePlanBo buildStagePlanBo(Integer beginStage,
                                                Integer leftAmount,
                                                LoanInfoNewItemFeign loan,
                                                Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap){
    return RepayReq.StagePlanBo.builder()
        //利息
        .fee(tnqBillClientProxy.unpaidAmt(bnpMap,BnpTypeEnum.INTEREST))
        //罚息
        .interest(tnqBillClientProxy.unpaidAmt(bnpMap,BnpTypeEnum.PENALTY))
        //滞纳金
        .lateFee(tnqBillClientProxy.unpaidAmt(bnpMap,BnpTypeEnum.LATE_FEE))
        //本金
        .principal(tnqBillClientProxy.unpaidAmt(bnpMap,BnpTypeEnum.PRINCIPAL))
        .stage(beginStage)
        .totalStage(loan.getLoanTerm())
        .stageOrderNo(loan.getBillNo())
        .totalAmount(leftAmount)
        //利息调减
        .interestFree(tnqBillClientProxy.adjAmt(bnpMap,BnpTypeEnum.INTEREST))
        //罚息调减
        .defaultInterestFree(tnqBillClientProxy.adjAmt(bnpMap,BnpTypeEnum.PENALTY))
        //滞纳金调减
        .penaltyFree(tnqBillClientProxy.adjAmt(bnpMap,BnpTypeEnum.LATE_FEE))
        .build();
  }
}
