package cn.caijiajia.fundcore.service.fundcore.batch.qhjt;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class QhjtSyncStagePlanServiceTest extends BaseMockTest {

    @InjectMocks
    private QhjtSyncStagePlanService service;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void testExecute() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());

        when(stageOrderMapper.countByExample(any())).thenReturn(1);
        TransLog transLog = new TransLog();
        transLog.setMerchDate(new Date());
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        when(transLogMapper.insertSelective(any())).thenReturn(1);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setUid("111111");
        when(stageOrderMapper.selectByExample(any())).thenReturn(Arrays.asList(stageOrder));

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), anyMap(), any());
        service.execute(DateUtils.addDay(new Date(), -1), new Date());
    }

    @Test
    public void getCount() {
    }

    @Test
    public void handle() {
    }

    @Test
    public void limit() {
    }
}