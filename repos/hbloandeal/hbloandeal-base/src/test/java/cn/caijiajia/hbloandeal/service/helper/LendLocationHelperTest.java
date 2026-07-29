package cn.caijiajia.hbloandeal.service.helper;

import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/30 10:37 PM
 */
public class LendLocationHelperTest extends BaseMockTest {
    @InjectMocks
    private LendLocationHelper lendLocationHelper;

    @Mock
    private Configs configs;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Test
    public void getLendPageConfigBo() {
        Map<String, LendV2PageBo> map = new HashMap<>();
        LendV2PageBo lendV2PageBo = new LendV2PageBo();
        map.put("LOAN", lendV2PageBo);
        when(configs.getLendV2PageConfig()).thenReturn(map);
        lendLocationHelper.getLendPageConfigBo("LOAN");
    }

    @Test
    public void convertLabelContent() {
        Map<String, String> map = new HashMap<>();
        map.put("noneMatchLocationDesc", "1");
        map.put("noneMatchLocationLabel", "2");
        lendLocationHelper.convertLabelContent("江苏省/苏州市", map);
    }

    @Test
    public void convertLabelContentV2() {
        Map<String, String> map = new HashMap<>();
        map.put("noneMatchLocationDesc", "1");
        map.put("noneMatchLocationLabel", "2");
        lendLocationHelper.convertLabelContent("上海市", map);
    }

    @Test
    public void queryUserLocationAddress() {
        when(personasFeignClient.getUserApplyInfo(Mockito.any())).thenReturn(null);
        lendLocationHelper.queryUserLocationAddress("1");
    }
}
