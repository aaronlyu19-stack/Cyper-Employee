package cn.sunline.service.maintest.withdraw;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.message.consumer.BpmLimitWhiteConsumer;
import cn.sunline.cls.base.facility.message.consumer.BpmLimitWhiteListMsg;
import cn.sunline.cls.base.facility.util.LoanInfoMapping;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.comm.respcode.WithdrawRespCode;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.service.api.tfb.proto.TFBPPSynReq;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.math.BigDecimal;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author wangtaotao
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Ignore
public class BizWithdrawTest extends BaseTest {

    @Autowired
    private WithDrawService withDrawService;
    @Value("classpath:withdraw/订单制放款仅本息.json")
    private Resource orderWithDraw;
    @Value("classpath:withdraw/随借随还订单制放款仅本息.json")
    private Resource orderWithDrawFreePay;
    @Value("classpath:ppsyn/订单制放款仅本息.json")
    private Resource orderPpsyn;
    @Value("classpath:withdraw/订单制放款双保费.json")
    private Resource orderWithDrawSubGuar;
    @Value("classpath:ppsyn/订单制放款双保费.json")
    private Resource orderPpsynSubGuar;
    @Value("classpath:withdraw/订单制放款仅本息利率超限.json")
    private Resource orderWithDrawRiskInteRateLimit;
    @Value("classpath:withdraw/订单制放款仅本息金额超限.json")
    private Resource orderWithDrawAmtLimit;
    @Value("classpath:withdraw/订单制放款仅本息用户总金额超限.json")
    private Resource orderWithDrawAmtLimitByUid;
    @Value("classpath:withdraw/订单制返现.json")
    private Resource orderWithDrawWithRebate;
    @Value("classpath:ppsyn/订单制返现.json")
    private Resource orderPpsynWithRebate;
    @Autowired
    private BpmLimitWhiteConsumer bpmLimitWhiteConsumer;
    @Autowired
    @Qualifier("tfdSetupWithdraw")
    private CommonProcessor tfdSetupWithdraw;
    @Autowired
    @Qualifier("tfbPPSyn")
    private CommonProcessor tfbPPSyn;
    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor commonProcessorBill;

    @Test
    public void withdrawAmtCheckTest(){
        BpmLimitWhiteListMsg bpmlimitwhite = loanTestObject("bpmlimitwhite", "addForWithdraw.json", BpmLimitWhiteListMsg.class);
        bpmLimitWhiteConsumer.dealLimitWhiteList(bpmlimitwhite);
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDraw);
        withdrawReq.getCustInfo().setUid("0980c7dc-33ed-473b-ad5c-955067c1a06f");
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(tfdSetupWithdrawResp);
        Assert.assertEquals(tfdSetupWithdrawResp.getRespCode(), WithdrawRespCode.WDCS_001.code());
        Assert.assertEquals(tfdSetupWithdrawResp.getRespDesc(), WithdrawRespCode.WDCS_001.message());
    }

    @Test
    public void withdrawWithFreePay() {
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDrawFreePay);
        TFDSetupWithdrawResp withdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals("S_000", withdrawResp.getRespCode());
        String billNo = withdrawResp.getBillNo();
        String exBizOrderId = withdrawResp.getExBizOrderId();
        // 校验订单放款中
        TNQOrderReq tnqOrderReq = withDrawService.checkLoanThirdPaying(billNo);
        // 支付回调
        TFBPPSynReq pushReq = withDrawService.buildTFBPPSynReq(billNo, exBizOrderId, orderPpsyn);
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 校验订单放款成功
        withDrawService.checkLoanSuccess(tnqOrderReq);
    }

    @Test
    public void withdrawSubGuar() {
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDrawSubGuar);
        TFDSetupWithdrawResp withdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals("S_000", withdrawResp.getRespCode());
        String billNo = withdrawResp.getBillNo();
        String exBizOrderId = withdrawResp.getExBizOrderId();
        // 校验订单放款中
        TNQOrderReq tnqOrderReq = withDrawService.checkLoanThirdPaying(billNo);
        // 支付回调
        TFBPPSynReq pushReq = withDrawService.buildTFBPPSynReq(billNo, exBizOrderId, orderPpsynSubGuar);
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 校验订单放款成功
        withDrawService.checkLoanSuccess(tnqOrderReq);
    }

    @Test
    public void withdrawRiskInteRateLimit() {
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDrawRiskInteRateLimit);
        TFDSetupWithdrawResp withdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals(WithdrawRespCode.WDCS_002.code(), withdrawResp.getRespCode());
        System.out.println(JSONObject.toJSONString(withdrawResp));
    }

    @Test
    public void withdrawWithOriginRebate() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithRebate, orderPpsynWithRebate);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertEquals(new BigDecimal(34520), LoanInfoMapping.getLoanOrigRebateAmt(respInfo.getLoanList().get(0)));
    }

    @Test
    public void withdrawAmtLimit() {
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDrawAmtLimit);
        TFDSetupWithdrawResp withdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals(WithdrawRespCode.WDCS_001.code(), withdrawResp.getRespCode());
        System.out.println(JSONObject.toJSONString(withdrawResp));
    }


    @Test
    public void withdrawAmtLimitByUid() {
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = withDrawService.buildTFDSetupWithdrawReq(orderWithDrawAmtLimitByUid);
        TFDSetupWithdrawResp withdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals(WithdrawRespCode.WDCS_001.code(), withdrawResp.getRespCode());
        System.out.println(JSONObject.toJSONString(withdrawResp));
    }

}
