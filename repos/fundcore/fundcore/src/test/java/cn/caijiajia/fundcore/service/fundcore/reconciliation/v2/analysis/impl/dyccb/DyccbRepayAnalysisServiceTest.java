package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.dyccb;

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
 * @date 2020-08-18
 */
public class DyccbRepayAnalysisServiceTest extends BaseMockTest {
    @InjectMocks
    private DyccbRepayAnalysisService dyccbRepayAnalysisService;

    @Test
    public void testParseFileIsEmpty(){
        String s = "";
        List<JSONObject> jsonObjects = dyccbRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(jsonObjects.size(),0);
    }


    @Test
    public void testParseFileSuccess(){
        String s = "" +
                "D|1|2|3|4|2020-08-17|6|1|8|0|10|1|121||S|1|2|3|4|2000|2020-08-17||8||10||12|E|D|1|2|3|2020-08-17|2000|2020-08-17|30.11|8||10||12|S";
        List<JSONObject> jsonObjects = dyccbRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    @Test(expected = CjjServerException.class)
    public void testParseFileException(){
        String s = "H|1|2|3|4|5|6||8||10||12|\n" +
                "D|1|2|3|4|2000|2020-08-17||8|||E\n" +
                "D|1|2|3|2020-08-17|2000|2020-08-17|30.11|8||10||12|S";
        dyccbRepayAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
    }
}
