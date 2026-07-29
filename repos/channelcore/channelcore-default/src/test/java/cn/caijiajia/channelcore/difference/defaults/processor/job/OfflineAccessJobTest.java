package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.OfflineAccessWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2025/2/25 15:03
 */
public class OfflineAccessJobTest {

    @InjectMocks
    private OfflineAccessJob job;

    @Mock
    private OfflineAccessWrapMapper offlineAccessWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(offlineAccessWrapMapper.queryDataByStatus(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList(new OfflineAccess()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList());

    }

    @Test
    public void execute() {
//        job.execute("{\"channel\":\"DXM\",\"limit\":2,\"nThread\":1,\"maxWaitTaskCount\":10,\"dayDiff\":-4}");
    }
}