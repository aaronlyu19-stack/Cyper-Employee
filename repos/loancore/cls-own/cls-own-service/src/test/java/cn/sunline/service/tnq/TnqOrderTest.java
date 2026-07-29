package cn.sunline.service.tnq;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 交易流水查询单测
 * @author wangtaotao
 */
@Ignore
public class TnqOrderTest extends BaseTest {

    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;

    @Test
    public void queryOrderWithEarlySettleAmt(){
        TNQOrderReq req = new TNQOrderReq();
        req.setExTxnSeq("e49aa304-786b-40d4-ad8c-043bc832d3dc");
        TNQOrderResp respInfo = (TNQOrderResp) tnqOrder.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertNotNull(respInfo.getEarlySettleAmt());
    }

    @Test
    public void queryOrderWithFreePay(){
        TNQOrderReq req = new TNQOrderReq();
        req.setExBizOrderId("8434ef64-0367-4b33-9c06-74f8a6e5e386");
        TNQOrderResp respInfo = (TNQOrderResp) tnqOrder.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
    }
}
