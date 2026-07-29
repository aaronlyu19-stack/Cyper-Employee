package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;

import javax.annotation.Resource;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class FundCoreFlowRestoreServiceTest extends BaseMockTest {

    @InjectMocks
    FundCoreFlowRestoreService service;
    @Mock
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Mock
    protected TaskExecutor taskExecutor;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    protected BizFlowClient bizFlowClient;

    @Test
    public void getAibankInitBfFlowList() {
        when(bfFlowInfoMapper.selectByExample(any())).thenReturn(null);
        service.getAibankInitBfFlowList(Arrays.asList("CH111"), Arrays.asList("CH111"));
    }

    @Test
    public void getAibankPausedBfFlowList() {
        when(bfFlowInfoMapper.selectByExample(any())).thenReturn(null);
        service.getAibankPausedBfFlowList(Arrays.asList("CH111"), Arrays.asList("CH111"));
    }

    @Test
    public void getInitBfFlowList() {
        when(bfFlowInfoMapper.selectByExample(any())).thenReturn(null);
        service.getInitBfFlowList(Arrays.asList("CH111"));
    }

    @Test
    public void getPausedBfFlowList() {
        when(bfFlowInfoMapper.selectByExample(any())).thenReturn(null);
        service.getPausedBfFlowList(Arrays.asList("CH111"));
    }

}