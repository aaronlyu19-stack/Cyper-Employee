package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xishbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.List;

/**
 * @author 胡彪
 * @date 2020-07-08
 */
public class XishbankRepayAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepayAnalysisService xishbankRepayAnalysisService;


    @Test
    public void testFileIsEmpty(){
        String s = "";
        List<JSONObject> jsonObjects = xishbankRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_REPAY);
        Assert.assertEquals(0, jsonObjects.size());
    }

    @Test
    public void testFile(){
        String s = "1@|@2@|@02@|@@|@20200709@|@0@|@0@|@0@|@S\n" +
                "1@|@2@|@00@|@1@|@20200709@|@0@|@0@|@0@|@S\n" +
                "1@|@2@|@02@|@2@|@@|@@|@@|@@|@F";
        List<JSONObject> jsonObjects = xishbankRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_REPAY);
        Assert.assertEquals(2, jsonObjects.size());
    }

    @Test(expected = CjjServerException.class)
    public void testFileException(){
        String s = "1@|@2@|@02@|@@|@20200709@|@0@|@0@|@0@|@S\n" +
                "1@|@2@|@00@|@1@|@20200709@|@0@|@0@|@0@|@S\n" +
                "1@|@2@|@02@|@2@|@@|@@|@@|@F";
        List<JSONObject> jsonObjects = xishbankRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_REPAY);
    }
}
