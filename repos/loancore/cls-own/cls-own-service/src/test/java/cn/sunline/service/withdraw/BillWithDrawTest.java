package cn.sunline.service.withdraw;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.own.service.api.tfb.proto.TFBPPSynReq;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 * 账单类产品放款
 * </pre>
 * Created by wangtaotao on 2021/1/7.
 */
@Ignore
public class BillWithDrawTest extends BaseTest {
    @Autowired
    @Qualifier("tfdSetupWithdraw")
    private CommonProcessor tfdSetupWithdraw;
    @Autowired
    @Qualifier("tfdWithdraw")
    private CommonProcessor tfdWithdraw;
    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;
    @Autowired
    @Qualifier("tfbPPSyn")
    private CommonProcessor tfbPPSyn;

    /**
     * 账单制单借据一次性还本付息
     */
    @Test
    public void test1(){
        String fileName = "账单制单借据一次性还本付息.json";
        // 订单号
        String billNo = epBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = loanTestObject("setupwithdraw",fileName,TFDSetupWithdrawReq.class);
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp)tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(tfdSetupWithdrawResp);
        Assert.assertEquals("S_000", tfdSetupWithdrawResp.getRespCode());
        // 贷款提用
        TFDWithdrawReq tfdWithdrawReq = loanTestObject("withdraw", fileName, TFDWithdrawReq.class);
        tfdWithdrawReq.setContrNo(tfdSetupWithdrawResp.getContrNo());
        tfdWithdrawReq.getWithdrawReq().setBillNo(billNo);
        tfdWithdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        TFDWithdrawResp tfdWithdrawResp = (TFDWithdrawResp)tfdWithdraw.process(tfdWithdrawReq);
        Assert.assertNotNull(tfdWithdrawResp);
        Assert.assertEquals("S_000", tfdWithdrawResp.getRespCode());
        // 查询cls_order
        TNQOrderReq tnqOrderReq = new TNQOrderReq();
        tnqOrderReq.setBillNoList(Lists.newArrayList(billNo));
        TNQOrderResp tnqOrderResp = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp);
        Assert.assertEquals("S_000", tnqOrderResp.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp.getOrderList().get(0).getOrderType());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp.getOrderList().get(0).getOrderAmt());
        Assert.assertEquals(new BigDecimal(0), tnqOrderResp.getOrderList().get(0).getDealAmt());
        Assert.assertEquals(OrderStatus.J, tnqOrderResp.getOrderList().get(0).getOrderStatus());
        // 支付回调
        TFBPPSynReq pushReq = loanTestObject("ppsyn", fileName, TFBPPSynReq.class);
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
        // 查询cls_order
        TNQOrderResp tnqOrderResp1 = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp1);
        Assert.assertEquals("S_000", tnqOrderResp1.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp1.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp1.getOrderList().get(0).getOrderType());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp1.getOrderList().get(0).getOrderAmt());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp1.getOrderList().get(0).getDealAmt());
        Assert.assertEquals(OrderStatus.S, tnqOrderResp1.getOrderList().get(0).getOrderStatus());
    }
}
