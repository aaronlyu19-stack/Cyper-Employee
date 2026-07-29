package cn.sunline.service.tnq;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;


/**
 * <pre>
 * 订单查询测试类
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
@Profile("local")
public class TnqBillDayTest extends BaseTest {

    @Autowired
    @Qualifier("tfmBillDayChange")
    private CommonProcessor tfmBillDayChange;
    @Autowired
    @Qualifier("tnqBillDay")
    private CommonProcessor tnqBillDay;

    /**
     * 1.正常还款日
     * 2.特殊运营配置还款日
     * 3.月末还款日
     */
    @Test
    public void test() {
        TNQBillDayReq req = new TNQBillDayReq();
        req.setUid("8E8bD6b7-7DCd-8Cda-5a01-Adfbc3Fc5C4b");
        req.setProductGroupCd("DCP_GROUP");
        req.setUpdateFlag(true);

        // 正常时间
        TFMBillDayChangeReq billDayChangeReq = new TFMBillDayChangeReq();
        billDayChangeReq.setContrNo("CP_GROUP20231225200115037CN00000");
        billDayChangeReq.setNewCycleDay(1);
        billDayChangeReq.setNewPmtDay(5);
        billDayChangeReq.setUpdatedBy("test");
        tfmBillDayChange.process(billDayChangeReq);
        TNQBillDayResp resp = (TNQBillDayResp) tnqBillDay.process(req);
        Assert.assertNotNull(resp);
        Assert.assertEquals("S_000", resp.getRespCode());
        Assert.assertEquals(21, (int) resp.getStmtDay());
        Assert.assertEquals(5, (int) resp.getPmtDay());

        // 特殊节点
        billDayChangeReq.setNewPmtDay(14);
        tfmBillDayChange.process(billDayChangeReq);
        resp = (TNQBillDayResp) tnqBillDay.process(req);
        Assert.assertNotNull(resp);
        Assert.assertEquals("S_000", resp.getRespCode());
        Assert.assertEquals(2, (int) resp.getStmtDay());
        Assert.assertEquals(17, (int) resp.getPmtDay());

        // 月末
        billDayChangeReq.setNewPmtDay(29);
        tfmBillDayChange.process(billDayChangeReq);
        resp = (TNQBillDayResp) tnqBillDay.process(req);
        Assert.assertNotNull(resp);
        Assert.assertEquals("S_000", resp.getRespCode());
        Assert.assertEquals(26, (int) resp.getStmtDay());
        Assert.assertEquals(10, (int) resp.getPmtDay());
    }

}