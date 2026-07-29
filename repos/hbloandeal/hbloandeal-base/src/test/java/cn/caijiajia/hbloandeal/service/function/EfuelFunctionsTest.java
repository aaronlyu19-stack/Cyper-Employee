package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.hbloandeal.delegator.EfuelFeignClient;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;

import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/27 6:38 PM
 */
public class EfuelFunctionsTest extends BaseMockTest {
    @InjectMocks
    private EfuelFunctions efuelFunctions;

    @Mock
    private EfuelFeignClient efuelFeignClient;


    @Test
    public void saveContractBehavior() {
        when(efuelFeignClient.beiDouGrayTag(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        efuelFunctions.userQualified(Mockito.any(), Mockito.any());
    }

    @Test
    public void saveContractBehaviorV2() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("UID", "12");
        map.put("12", "12");
        when(efuelFeignClient.beiDouGrayTag(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(map);
        efuelFunctions.userQualified(Mockito.any(), Mockito.any());
    }
}
