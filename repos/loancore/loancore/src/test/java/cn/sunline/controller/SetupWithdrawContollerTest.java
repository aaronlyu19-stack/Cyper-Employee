/*
package cn.sunline.controller;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.BaseTest;
import cn.sunline.SetupWithdrawContoller;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

*/
/**
 * @author yuyizhao
 *//*

public class SetupWithdrawContollerTest extends BaseTest {
  private static final String PATH = "tfdSetupWithdraw";
  @Autowired
  private SetupWithdrawContoller setupWithdrawContoller;

 @Test(expected = CjjClientException.class)
 @Ignore
  public void exception() {
    TFDSetupWithdrawReq withdrawReq = new TFDSetupWithdrawReq();
    TFDSetupWithdrawResp tfdSetupWithdrawResp = setupWithdrawContoller.tfdSetupWithdraw(withdrawReq);
    Assert.assertTrue(tfdSetupWithdrawResp != null);
  }

  @Test
  @Ignore
  public void createLoanReg() {
    TFDSetupWithdrawReq withdrawReq = loanTestObject(PATH,"case1Req.json",TFDSetupWithdrawReq.class);
    TFDSetupWithdrawResp tfdSetupWithdrawResp = setupWithdrawContoller.tfdSetupWithdraw(withdrawReq);
    Assert.assertTrue(tfdSetupWithdrawResp != null&& tfdSetupWithdrawResp.getRespCode().equals("S_000"));
  }


}
*/
