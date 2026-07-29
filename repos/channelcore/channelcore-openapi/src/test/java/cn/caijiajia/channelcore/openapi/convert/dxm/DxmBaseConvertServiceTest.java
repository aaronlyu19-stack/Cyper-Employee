package cn.caijiajia.channelcore.openapi.convert.dxm;

import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/12/10 16:25
 */
public class DxmBaseConvertServiceTest {

    @InjectMocks
    private DxmBaseConvertService dxmBaseConvertService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertPayingStatus() {
        dxmBaseConvertService.convertPayingStatus(DxmResCode.WRONG_ERROR,"您的还款交易正在处理中，稍后可以通过“还款记录”查询结果～");
    }
}