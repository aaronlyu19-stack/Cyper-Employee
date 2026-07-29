package cn.caijiajia.hbloandeal.service.helper;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.util.decision.DecisionRoute;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/6/1 10:50 PM
 */
@Slf4j
public class RepaymentHelperTest extends BaseMockTest {
    @InjectMocks
    private RepaymentHelper repaymentHelper;

    @Mock
    private Configs configs;

    @Mock
    private DecisionRoute decisionRoute;

    @Test
    public void buildLendLocationDto() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("1", "2");
        when(configs.getAvailableRepayTime()).thenReturn(jsonObject);

        when(decisionRoute.getDecisionResult(Mockito.any(), Mockito.any())).thenReturn("异常");

        try {
            repaymentHelper.isAvailableRepay();
        } catch (Exception e) {
            log.info("异常", e);
        }
    }

}
