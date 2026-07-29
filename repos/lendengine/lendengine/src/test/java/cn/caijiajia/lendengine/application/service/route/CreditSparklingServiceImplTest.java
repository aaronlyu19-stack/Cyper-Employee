package cn.caijiajia.lendengine.application.service.route;

import cn.caijiajia.lendengine.application.ApplicationTest;
import cn.caijiajia.lendengine.service.route.ICreditSparklingService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@Ignore
public class CreditSparklingServiceImplTest extends ApplicationTest {

    @Autowired
    private ICreditSparklingService creditSparklingService;

    @Test
    public void getCreditSparklingResultTest() {

        Map<String, Object> result = creditSparklingService.getCreditSparklingResult("1cd253c6-c747-47da-88e0-a3d3b4f8ed98", true, "API_TCJR", false);
        assert (result != null);

    }

}