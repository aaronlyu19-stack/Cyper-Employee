/*

package cn.sunline.service;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

public class SetupWithdrawTest extends BaseTest {
  private static final String PATH = "withdraw";
  @Autowired
  @Qualifier("tfdSetupWithdraw")
  private CommonProcessor commonProcessor;


  @Test
  public void createLoanReg() {
    TFDSetupWithdrawReq withdrawReq = loanTestObject(PATH,"withdrawReq.json",TFDSetupWithdrawReq.class);
    TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp)commonProcessor.process(withdrawReq);
    Assert.assertTrue(tfdSetupWithdrawResp != null&& tfdSetupWithdrawResp.getRespCode().equals("S_000"));
  }
}
*/
