package cn.sunline;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustInfo;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.own.batch.tools.Daily6000ProcessService;
import cn.sunline.cls.own.batch.tools.Daily6001StmtProcessService;
import cn.sunline.cls.own.batch.tools.PrepareContext;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.spring.ServiceDaemon;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import com.alibaba.fastjson.JSON;
import org.apache.commons.io.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;


/**
 * @author yuyizhao
 */
@RunWith(ClsSpringJUnit4ClassRunner.class)
@SpringBootTest(classes = {ServiceDaemon.class})
@ActiveProfiles("local")
public class BaseTest {
  public static final String UID = "ut_000000";
  public static final String UT = "ut";
  public static final String DCP_GROUP = "DCP_GROUP";
  public static final String BT_GROUP = "BT_GROUP";
  public static final String CHANNEL = "test";
  public static final CustInfo CUST_INFO = new CustInfo();
  public static final String CCICBANK = "CCICBANK";
  public static final String CCICBANK_FBBANK = "FBBANK";
  public static final String PRODUCT_BALANCE_TRANSFER = "BALANCE_TRANSFER";
  public static final String PRODUCT_FLASH_PAY = "FLASH_PAY";
  public static final String PRODUCT_BALANCE_TRANSFER_3 = "BALANCE_TRANSFER_3";
  public static final String PRODUCT_FLASH_PAY_3 = "FLASH_PAY_3";
  public static final String BT = "BALANCE_TRANSFER";
  public static final String ENJOY_PAY = "ENJOY_PAY";
  @Autowired
  @Qualifier("tfdSetupWithdraw")
  protected CommonProcessor tfdSetupWithdraw;
  @Autowired
  @Qualifier("tfdWithdraw")
  protected CommonProcessor tfdWithdraw;
  @Autowired
  @Qualifier("tnqOrder")
  protected CommonProcessor tnqOrder;
  @Autowired
  @Qualifier("tfbPPSyn")
  protected CommonProcessor tfbPPSyn;
  @Autowired
  protected PrepareContext prepareContext;
  @Autowired
  protected Daily6000ProcessService daily6000ProcessService;
  @Autowired
  protected Daily6001StmtProcessService daily6001StmtProcessService;
  @Autowired
  protected LoanInquirer loanInquirer;


  static {
    CUST_INFO.setUid(UID);
  }

  static {
    CUST_INFO.setUid(UID);
  }

  @Before
  public void prepeare() {
    KC.threadLocal.setCurrentOrg(Constants.ORG);
  }

  public String applyNo() {
    return UT + "_" + "le" + "_" + DateUtils.format(new Date(), DateUtils.YYMMDD) + "_" + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String repayNo() {
    return UT + "_" + "re" + "_" + DateUtils.format(new Date(), DateUtils.YYMMDD) + "_" + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String btBillNo() {
    return "BT" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String ctBillNo() {
    return "CT" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String epBillNo() {
    return "EP" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String custNo() {
    return UT + "_" + "cn" + "_" + DateUtils.format(new Date(), DateUtils.YYMMDD) + "_" + Math.abs(UUID.randomUUID().toString().hashCode());
  }

  public String card() {
    return UT + "_" + "card" + "_" + DateUtils.format(new Date(), DateUtils.YYMMDD) + "_" + Math.abs(UUID.randomUUID().toString().hashCode());
  }

/*  private String loanCaseJson(String path, String fileName) {
    try {
      ClassLoader classLoader = this.getClass().getClassLoader();
      InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
          classLoader.getResourceAsStream(path + File.separator + fileName);
      byte[] data = new byte[resource.available()];
      resource.read(data);
      String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
      resource.close();
      return json;
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

 protected <T> T loanTestObject(String path, String fileName, Class<T> clazz) {
    String data = loanCaseJson(path, fileName);
    return JSON.parseObject(data, clazz);
  }*/
  @Test
  public void testLoanCaseJson() {
    //TFDSetupWithdrawReq withdrawReq = loanTestObject("", "test.json", TFDSetupWithdrawReq.class);
    TFDSetupWithdrawReq withdrawReq = new TFDSetupWithdrawReq();
    Assert.assertNotNull(withdrawReq);
  }

  /**
   * 执行指定的日切，让订单逾期，测试逾期还款的场景。
   */
 /* protected void cutDay(Date cutDay, List<Long> loanIds, List<Long> stmtIds) {
    try {
      prepareContext.prepare(cutDay);
      if (!CollectionUtils.isEmpty(loanIds)) {
        daily6000ProcessService.process(loanIds);
      }
      if (!CollectionUtils.isEmpty(stmtIds)) {
        daily6001StmtProcessService.process(stmtIds);
      }
    } finally {
      prepareContext.clear();
    }
  }*/


}
