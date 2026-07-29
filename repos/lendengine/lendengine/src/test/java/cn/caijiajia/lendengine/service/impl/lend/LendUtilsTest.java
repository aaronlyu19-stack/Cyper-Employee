package cn.caijiajia.lendengine.service.impl.lend;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class LendUtilsTest {

    @InjectMocks
    private LendUtils lendUtils;

    @Mock
    private FundConfigUtilService fundConfigService;

    @Mock
    private Configs configs;

    public void isLightAssetMock(boolean flag) {
        MockitoAnnotations.initMocks(this);
        try {
            Class<LendUtils> lendUtilsClass = LendUtils.class;
            Field lendUtilsField = lendUtilsClass.getDeclaredField("lendUtils");
            lendUtilsField.setAccessible(true);
            lendUtilsField.set(null, lendUtils);
        } catch (Exception e) {
            e.printStackTrace();
        }
        when(fundConfigService.isLightAssetBank(any())).thenReturn(flag);
    }
}