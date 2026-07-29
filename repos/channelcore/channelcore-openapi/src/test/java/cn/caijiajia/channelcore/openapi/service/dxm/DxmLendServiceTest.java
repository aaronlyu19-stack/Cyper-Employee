package cn.caijiajia.channelcore.openapi.service.dxm;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/17 14:14
 */
public class DxmLendServiceTest {

    @InjectMocks
    private DxmLendService dxmLendService;

    @Mock
    private DxmdLendResultServiceImpl dxmdLendResultService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void lendResultNotify() {
        dxmLendService.lendResultNotify("1111");
    }
}