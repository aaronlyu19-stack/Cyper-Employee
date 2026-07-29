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
public class XishbankLendAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XishbankLendAnalysisService xishbankLendAnalysisService;


    @Test
    public void testFileIsEmpty(){
        String s = "";
        List<JSONObject> jsonObjects = xishbankLendAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(0, jsonObjects.size());
    }

    @Test
    public void testFile(){
        String s = "EDCRD2020070100001110P@|@6@|@20200702@|@0@|@0@|@0@|@S\n" +
                "EDCRD2020070100001110R@|@6@|@20200702@|@0@|@0@|@0@|@S\n" +
                "EDCRD2020070100001110S@|@6@|@20200702@|@0@|@0@|@0@|@S\n" +
                "EDCRD20200702000055302@|@6@|@@|@0@|@0@|@0@|@F\n" +
                "EDCRD20200702000055303@|@6@|@@|@0@|@0@|@0@|@F\n" +
                "EDCRD20200702000055304@|@6@|@@|@0@|@0@|@0@|@F\n" +
                "EDCRD20200702000055305@|@6@|@@|@0@|@0@|@0@|@F\n" +
                "EDCRD20200702000055306@|@6@|@20200702@|@1000@|@1000@|@23.38@|@S\n" +
                "EDCRD20200702000055802@|@6@|@20200702@|@0@|@0@|@0@|@S";
        List<JSONObject> jsonObjects = xishbankLendAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(9, jsonObjects.size());
    }

    @Test(expected = CjjServerException.class)
    public void testFileException(){
        String s = "EDCRD20200702000055305@|@6@|@@|@0@|@0@|@0\n" +
                "EDCRD20200702000055306@|@6@|@20200702@|@1000@|@1000@|@23.38@|@S";
        List<JSONObject> jsonObjects = xishbankLendAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
    }
}
