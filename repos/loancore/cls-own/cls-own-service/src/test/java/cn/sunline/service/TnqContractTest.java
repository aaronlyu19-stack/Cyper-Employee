package cn.sunline.service;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.tnq.proto.*;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.RefundList;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeResp;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.rpc.common.txn.process.RespInfo;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yuyizhao
 */
@Ignore
public class TnqContractTest extends BaseTest {

  @Autowired
  @Qualifier("tnqContract")
  private CommonProcessor commonProcessor;
  @Autowired
  @Qualifier("tnqBillDay")
  private CommonProcessor commonProcessorBill;
  @Autowired
  @Qualifier("tfmBillDayChange")
  private CommonProcessor commonProcessorBillChange;
  @Autowired
  @Qualifier("tfcReturnNotice")
  private CommonProcessor commonProcessorReturn;
  @Autowired
  @Qualifier("tnqBill")
  private CommonProcessor commonProcessorTnqBill;
  @Autowired
  @Qualifier("tnqOrder")
  private CommonProcessor commonProcessorTnqOrder;
  @Autowired
  @Qualifier("tnqTerm")
  private CommonProcessor commonProcessorTnqTerm;
  @Autowired
  @Qualifier("tntStmtQuery")
  private CommonProcessor commonProcessorTntStmtQuery;
  @Autowired
  @Qualifier("tnqProduct")
  private CommonProcessor commonProcessorTnqProduct;
  @Autowired
  @Qualifier("tnqProductGroup")
  private CommonProcessor commonProcessorTnqProductGroup;
  @Autowired
  @Qualifier("tnqDefaultLoanTerm")
  private CommonProcessor commonProcessorTnqDefaultLoanTerm;
/*
  @MockBean
  private ContrInquirer contrInquirer;

  @MockBean
  private OrderInquirer orderInquirer;

  @MockBean
  private ContractManager contractManager;

  @MockBean
  private CustManager custManager;

  @MockBean
  private LoanInquirer loanInquirer;

  @Before
  public void setUp() {
    ContrInquirerMock.stab(contrInquirer);
    OrderInquirerMock.stab(orderInquirer);
    ContractManagerMock.stab(contractManager);
    CustManagerMock.stab(custManager);
    LoanInquirerMock.stab(loanInquirer);
  }*/

  @Test
  public void tnqBillDayTest(){
    TNQBillDayReq req = new TNQBillDayReq();
    req.setUid("cyy000055");
    TNQBillDayResp resp = (TNQBillDayResp)commonProcessorBill.process(req);
    Assert.assertTrue(resp != null);

  }

  @Test
  public void tfmBillDayChangeTest(){
    TFMBillDayChangeReq req = new TFMBillDayChangeReq();
    req.setContrNo("con0000056");
    req.setNewCycleDay(1);
    req.setNewPmtDay(10);
    req.setUpdatedBy("HB");
    TFMBillDayChangeResp resp = (TFMBillDayChangeResp)commonProcessorBillChange.process(req);
    Assert.assertTrue(resp != null);

  }

  @Test
  public void tnqContractProcessTest(){
    TNQContractReq contractReq = new TNQContractReq();
    contractReq.setUid("BT201223639619979");
    contractReq.setRange("B");
    RespInfo tnqContractResp = commonProcessor.process(contractReq);
    Assert.assertTrue(tnqContractResp != null);
  }

  @Test
  public void tnqContractWithLoanCountTest(){
    TNQContractReq contractReq = new TNQContractReq();
    contractReq.setUid("BT201223639619979");
    contractReq.setRange("B");
    contractReq.setExtendField("LOAN");
    TNQContractResp tnqContractResp = (TNQContractResp)commonProcessor.process(contractReq);
    Assert.assertTrue(tnqContractResp != null);
  }

  @Test
  public void tfcReturnNotice(){
    TFCReturnNoticeReq req = new TFCReturnNoticeReq();
    req.setBillNo("bill1607340793836");
    req.setRefundSerNo("rs00002");
    req.setReturnAmt(new BigDecimal(100));
    req.setFullRefundInd("Y");
    List<RefundList> refundLists = new ArrayList<>();
    req.setRefundList(refundLists);
    TFCReturnNoticeResp resp = (TFCReturnNoticeResp)commonProcessorReturn.process(req);
    Assert.assertTrue(resp != null);
  }

  @Test
  public void tnqBillQuery(){
    TNQBillReq req = new TNQBillReq();
    req.setUid("cyy000055");
    req.setBillNos(Lists.newArrayList("bill1603864120691"));
    req.setRange("T");
    RespInfo respInfo = commonProcessorTnqBill.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tnqOrderQuery(){
    TNQOrderReq req = new TNQOrderReq();
    req.setBillNoList(Lists.newArrayList("bill1603864120691"));
    RespInfo respInfo = commonProcessorTnqOrder.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tnqTermQuery(){
    TNQTermReq req = new TNQTermReq();
    req.setTermIds(Lists.newArrayList("bill16062243533930"));
    RespInfo respInfo = commonProcessorTnqTerm.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tntStmtQuery(){
    TNTStmtQueryReq req = new TNTStmtQueryReq();
    req.setContrNo("con0000056");
    req.setStmtNoList(Lists.newArrayList("202011"));
    RespInfo respInfo = commonProcessorTntStmtQuery.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tnqProductQuery(){
    TNQProductReq req = new TNQProductReq();
    req.setProductCd("FLASH_PAY");
    req.setLoanTerm(1);
    req.setRange("S");
    RespInfo respInfo = commonProcessorTnqProduct.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tnqProductGroupQuery(){
    TNQProductGroupReq req = new TNQProductGroupReq();
    req.setProductGroupCd("DCP_GROUP");
    RespInfo respInfo = commonProcessorTnqProductGroup.process(req);
    Assert.assertTrue(respInfo != null);
  }

  @Test
  public void tnqDefaultLoanTermQuery(){
    TNQDefaultLoanTermReq req = new TNQDefaultLoanTermReq();
    req.setUid("cyy000055");
    req.setProductGroupType(ProductGroupType.D);
    RespInfo respInfo = commonProcessorTnqDefaultLoanTerm.process(req);
    Assert.assertTrue(respInfo != null);
  }
}
