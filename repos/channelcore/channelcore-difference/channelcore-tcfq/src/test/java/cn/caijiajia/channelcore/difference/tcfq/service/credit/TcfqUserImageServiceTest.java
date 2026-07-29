package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;


import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqUserImageServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqUserImageService service;
    @Mock
    private CommonService commonService;
    @Mock
    private FileService fileService;

    @Test
    public void test() throws Exception {
        when(commonService,"egressPostDownload",any(),any(),any(),any()).thenReturn(null);
        service.getUserImages("a","b","c");
    }

}