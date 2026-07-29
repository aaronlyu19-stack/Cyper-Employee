package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingLogDto;
import cn.caijiajia.fundcore.domain.ClearingLog;
import cn.caijiajia.fundcore.mapper.ClearingLogMapper;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class ClearingLogServiceTest extends BaseMockTest {

    @InjectMocks
    ClearingLogService service;
    @Mock
    private ClearingLogMapper clearingLogMapper;
    @Test
    public void batchSaveLog() {
        ClearingLog clearingLog = new ClearingLog();
        clearingLogMapper.batchInsert(Arrays.asList(clearingLog));

        service.batchSaveLog(Arrays.asList(new ClearingLogDto()));
    }

    @Test
    public void listClearingLog() {

        ClearingLog clearingLog = new ClearingLog();

        when(clearingLogMapper.selectByExample(any())).thenReturn(Arrays.asList(clearingLog));
        service.listClearingLog("CH111");
    }

    @Test
    public void updateLog() {
        when(clearingLogMapper.updateByPrimaryKeySelective(any())).thenReturn(1);

        service.updateLog(new ClearingLogDto());

    }
}