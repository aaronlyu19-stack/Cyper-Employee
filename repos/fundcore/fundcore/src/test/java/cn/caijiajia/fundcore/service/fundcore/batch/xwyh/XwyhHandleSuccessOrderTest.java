package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class XwyhHandleSuccessOrderTest extends BaseMockTest {

    @InjectMocks
    XwyhHandleSuccessOrder service;

    @Test(expected = Exception.class)
    public void execute() {
        when(stageOrderService.countSuccessOrderByDate(any())).thenReturn(1);
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getSuccessOrderByLimit(any(), anyInt(), anyInt())).thenReturn(Arrays.asList(stageOrder));

        Map<String, Map<String, Object>> map = new HashMap<>();
        Map<String, Object> map1 = new HashMap<>();
        map1.put("xwyh_channelNo", "xwyh_channelNo");
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), map1);
        when(configs.getBankProperties()).thenReturn(map);
        service.execute(new Date());
    }
}