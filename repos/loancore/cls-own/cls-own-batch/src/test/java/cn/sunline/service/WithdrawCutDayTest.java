/*
package cn.sunline.service;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class WithdrawCutDayTest extends BaseTest {
  private static final String PATH = "withdraw";

  @Test
  public void test(){
    PushResp resp = prepareBill();
    ClsLoan loan = loanInquirer.findLoanByBillNo(resp.getBillNo());
    Date date = loan.getNextCycleDate();
    List<Long> loanIds = Lists.newArrayList();
    loanIds.add(loan.getId());
    cutDay(date, loanIds,Lists.newArrayList());
  }

  private PushResp prepareBill(){
    // 订单号
    String billNo = btBillNo();
    String exBizOrderId = UUID.randomUUID().toString();
    // 开户放款
    TFDSetupWithdrawReq withdrawReq = loanTestObject(PATH,"withdrawReq.json",TFDSetupWithdrawReq.class);
    withdrawReq.setApplyNo(applyNo());
    initWithdrawReq(withdrawReq.getWithdrawReq(),billNo,exBizOrderId);
    TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp)tfdSetupWithdraw.process(withdrawReq);
    Assert.assertNotNull(tfdSetupWithdrawResp);
    Assert.assertEquals("S_000", tfdSetupWithdrawResp.getRespCode());

    // 支付回调
    PushReq pushReq = loanTestObject(PATH, "pushReq.json", PushReq.class);
    pushReq.setBillNo(billNo);
    pushReq.setExBizOrderId(exBizOrderId);
    List<ScheduleReq> scheduleList = pushReq.getScheduleList();
    for (int i = 0; i < scheduleList.size(); i++) {
      ScheduleReq scheduleReq = scheduleList.get(i);
      scheduleReq.setTermId(billNo + i);
    }
    PushResp pushResp = (PushResp)tfbPPSyn.process(pushReq);
    Assert.assertNotNull(pushResp);
    Assert.assertEquals("S_000", pushResp.getRespCode());

    return pushResp;
  }

  private void initWithdrawReq(WithdrawReq withdrawReq,String billNo,String exBizOrderId){
    withdrawReq.setBillNo(billNo);
    withdrawReq.setExBizOrderId(exBizOrderId);
  }

}*/
