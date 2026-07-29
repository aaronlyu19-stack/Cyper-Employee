package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.List;

/**
 * @author 胡彪
 * @date 2020-07-09
 */
public class XishbankRepayReconServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankRepayReconService xishbankRepayReconService;

    @Test
    public void testGetTransLogExample(){
        JSONObject object = new JSONObject();
        object.put("repayNo","1");

        StageOrder order = new StageOrder();
        order.setStageOrderNo("2");
        xishbankRepayReconService.getTransLogExample(object, order);
    }

    @Test
    public void testGetRepaySubTransTypeList(){
        List<String> repaySubTransTypeList = xishbankRepayReconService.getRepaySubTransTypeList();
        Assert.assertEquals(repaySubTransTypeList.get(0),"NOTIFY_FUND");
    }
}
