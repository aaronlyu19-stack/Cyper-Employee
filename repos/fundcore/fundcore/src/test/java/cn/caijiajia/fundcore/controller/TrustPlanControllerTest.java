package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrustPlanControllerTest extends BaseMockTest {

    @InjectMocks
    TrustPlanController controller;
    @Mock
    private FundCoreService fundCoreService;

    @Test
    public void testQueryTrustAssetId(){
        Map<String, List<Map<String, String>>> map = new HashMap<>();
        when(fundCoreService.queryTrustAssetId()).thenReturn(map);

        Map<String, List<Map<String, String>>> result = controller.queryTrustAssetId();
        Assert.assertEquals(map,result);
    }

}