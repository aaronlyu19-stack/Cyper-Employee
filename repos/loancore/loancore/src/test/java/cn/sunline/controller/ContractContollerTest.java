package cn.sunline.controller;

import cn.sunline.BaseTest;
import cn.sunline.ContractContoller;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author yuyizhao
 */
@Ignore
public class ContractContollerTest extends BaseTest {
  @Autowired
  private ContractContoller contractContoller;

  @Test
  @Ignore
  public void tnqContractTest(){
    TNQContractReq contractReq = new TNQContractReq();
    contractReq.setUid("uid0000010");
    contractReq.setRange("B");
    TNQContractResp tnqContractResp = contractContoller.tnqContract(contractReq);
    Assert.assertTrue(tnqContractResp != null);
  }

  @Test
  @Ignore
  public void tnqContractWithLoanCountTest(){
    TNQContractReq contractReq = new TNQContractReq();
    contractReq.setUid("uid0000010");
    contractReq.setRange("B");
    contractReq.setExtendField("LOAN");
    TNQContractResp tnqContractResp = contractContoller.tnqContract(contractReq);
    Assert.assertTrue(tnqContractResp != null);
  }

}
