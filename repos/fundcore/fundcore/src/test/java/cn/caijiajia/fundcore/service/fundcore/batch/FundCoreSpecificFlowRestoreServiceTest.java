package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class FundCoreSpecificFlowRestoreServiceTest extends BaseMockTest {

    @InjectMocks
    FundCoreSpecificFlowRestoreService service;
    @Mock
    private BfFlowService bfFlowService;

    @Test
    public void processSpecificTask() {

        Map<String, List<String>> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), Arrays.asList("CH11"));
        when(configs.getSpecificBizFlowJobBsKey()).thenReturn(map);

        when(bfFlowService.countBfFlowInfoExampleByTaskAndStatus(anyList(),any())).thenReturn(0);
        service.processSpecificTask();

    }
}