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
public class XishbankCompensatoryAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XishbankCompensatoryAnalysisService xishbankCompensatoryAnalysisService;


    @Test
    public void testFileIsEmpty(){
        String s = "";
        List<JSONObject> jsonObjects = xishbankCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(0, jsonObjects.size());
    }

    @Test
    public void testFile(){
        String s = "1@|@2@|@20200707@|@0@|@10@|@0@|@11.11@|@@|@S@|@@|@@|@1\n" +
                "1@|@2@|@20200707@|@2@|@100@|@100@|@@|@@|@F@|@@|@@|@0\n" +
                "1@|@2@|@20200707@|@0@|@0@|@0@|@0@|@20200714@|@S@|@@|@@|@0";
        List<JSONObject> jsonObjects = xishbankCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(2, jsonObjects.size());
    }

    @Test(expected = CjjServerException.class)
    public void testFileException(){
        String s = "1@|@2@|@20200707@|@10@|@11.11@|@0@|@0@|@\n" +
                "1@|@2@|@20200707@|@@|@@|@@|@@|@@|@F\n" +
                "1@|@2@|@20200707@|@0@|@0@|@0@|@0@|@20200714@|@S";
        List<JSONObject> jsonObjects = xishbankCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
    }
}
