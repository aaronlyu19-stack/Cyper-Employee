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
public class DyccbCompensatoryAnalysisServiceTest extends BaseMockTest {
    @InjectMocks
    private DyccbCompensatoryAnalysisService dyccbCompensatoryAnalysisService;

    @Test
    public void testParseFileIsEmpty(){
        String s = "";
        List<JSONObject> jsonObjects = dyccbCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(jsonObjects.size(),0);
    }


    @Test
    public void testParseFileSuccess(){
        String s = "H|1|2|3|4|5|6||8||10||12|\n" +
                "D|1|2|3|4|5|6||8||10||E|\n" +
                "D|1|2|3|4|5|34.34||8||10||S|";
        List<JSONObject> jsonObjects = dyccbCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
        Assert.assertEquals(jsonObjects.size(),1);
    }

    @Test(expected = CjjServerException.class)
    public void testParseFileException(){
        String s = "H|1|2|3|4|5|6||8||10||12|\n" +
                "D|1|2|3|4|5|6||8||10\n" +
                "D|1|2|3|4|5|34.34||8||10||S|";
        dyccbCompensatoryAnalysisService.parseFile(s, ReconciliationConstant.TYPE_COMPENSATORY);
    }
}
