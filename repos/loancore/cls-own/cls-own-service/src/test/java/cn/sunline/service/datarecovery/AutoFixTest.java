package cn.sunline.service.datarecovery;

import cn.sunline.BaseTest;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixResp;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/2/22.
 */
@Ignore
public class AutoFixTest extends BaseTest {

    @Autowired
    @Qualifier("saveTermFix")
    private CommonProcessor saveTermFix;

    @Test
    public void saveTermFixSyncTest(){
        TermFixReq req = new TermFixReq();
        req.setBillNo("BT202112281000092");
        req.setTermNo(1);
        req.setFixType("REPAIR");
        req.setExtend("{\"eventId\":\"-1\",\"adjustStatus\":\"S\"}");
        req.setUid("b42ee4fc-8543-4984-98c2-4a5d8b78c83e");
        TermFixResp termFixResp = (TermFixResp) saveTermFix.process(req);
        Assert.assertNotNull(termFixResp);
        Assert.assertEquals("S_000", termFixResp.getRespCode());
    }

    @Test
    public void saveTermFixRepairExceedStatusTest(){
        TermFixReq req = new TermFixReq();
        req.setBillNo("BT220210512426125");
        req.setTermNo(1);
        req.setFixType("REPAIR_EXCEED_STATUS");
        req.setExtend("{\"preOverdueStatus\":\"M1\"}");
        req.setUid("cyy000055");
        TermFixResp termFixResp = (TermFixResp) saveTermFix.process(req);
        Assert.assertNotNull(termFixResp);
        Assert.assertEquals("S_000", termFixResp.getRespCode());
    }

    @Test
    public void saveTermFixRepairRepayTest(){
        TermFixReq req = new TermFixReq();
        req.setBillNo("BT2202102112851420");
        req.setTermNo(1);
        req.setFixType("REPAIR_REPAY");
        req.setExtend("{{\"preClsTermExt\":{\"schdTotalRebateAmt\":200},\"eventId\":\"0\",\"loanExtraContent\":\"{\\\"channel\\\":\\\"wanda\\\",\\\"incomeSerial\\\":\\\"dwadnnkkkkkdw\\\"}\"}");
        req.setUid("cyy000055");
        TermFixResp termFixResp = (TermFixResp) saveTermFix.process(req);
        Assert.assertNotNull(termFixResp);
        Assert.assertEquals("S_000", termFixResp.getRespCode());
    }
}
