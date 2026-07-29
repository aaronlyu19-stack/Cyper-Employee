package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/2 16:55
 */
public class DxmUserBaseInfoFixServiceImplTest {

    @InjectMocks
    private DxmUserBaseInfoFixServiceImpl dxmUserBaseInfoFixService;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Before
    public void before(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void fixType() {
        dxmUserBaseInfoFixService.fixType();
    }

    @Test
    public void fixByJob() {
        dxmUserBaseInfoFixService.fixByJob("{\"fixType\":\"FIX_DXM_USER_BASE_INFO\",\"fixBy\":\"JOB\",\"fixData\":[{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"nation\":\"汉\",\"cardValidDateBegin\":\"20011122\",\"cardValidDateEnd\":\"20401122\",\"issueGroup\":\"公安局\"},{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"nation\":\"汉\",\"cardValidDateBegin\":\"20011122\",\"cardValidDateEnd\":\"长期\",\"issueGroup\":\"公安局\"},{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"nation\":\"汉\",\"cardValidDateBegin\":\"\",\"cardValidDateEnd\":\"长期\",\"issueGroup\":\"公安局\"},{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"nation\":\"汉\",\"cardValidDateBegin\":\"\",\"cardValidDateEnd\":\"\",\"issueGroup\":\"公安局\"}]}");
    }
}