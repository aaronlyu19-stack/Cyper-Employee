package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.domain.base.QueryRefundBillDef;
import cn.caijiajia.repayengine.repository.RefundBillRepository;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenario;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenarioDecider;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.redis.RedisService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * REQ-34526 退款单归档查询时间字段映射测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class RefundBillQueryServiceImplTest {

    @InjectMocks
    private RefundBillQueryServiceImpl service;

    @Mock
    private ArchiveQueryScenarioDecider decider;

    @Mock
    private RefundBillRepository repository;

    @Mock
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Mock
    private Configs configs;

    @Mock
    private RedisService redisService;

    @Before
    public void setUp() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setDefaultArchiveTimeRangeEnabled(true);
        config.setDefaultArchiveTimeRangeDays(30);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        ReflectionTestUtils.setField(service, "modelMapper", new ModelMapper());
    }

    @Test
    public void archivedQueryWithoutTime_fillsCreateAtRangeOnly() {
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRefundBillPage(any(RefundBillQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(Lists.newArrayList());
        Mockito.when(archiveColdQueryGateway.countRefundBill(any(RefundBillQuery.class), any(ArchiveQueryConfig.class)))
                .thenReturn(0L);

        QueryRefundBillDef def = buildDef();
        service.findByDef(def);

        ArgumentCaptor<RefundBillQuery> captor = ArgumentCaptor.forClass(RefundBillQuery.class);
        Mockito.verify(archiveColdQueryGateway)
                .findRefundBillPage(captor.capture(), anyInt(), anyInt(), any(ArchiveQueryConfig.class));

        RefundBillQuery query = captor.getValue();
        assertNotNull(query.getTimeStart());
        assertNotNull(query.getTimeEnd());
        assertEquals(addDays(query.getTimeEnd(), -30), query.getTimeStart());
        assertNull(query.getRefundSubmitDatetimeStart());
        assertNull(query.getRefundSubmitDatetimeEnd());
    }

    @Test
    public void refundSubmitDatetime_isBusinessFilterOnly() {
        Date routeStart = addDays(new Date(), -90);
        Date routeEnd = new Date();
        Date refundSubmitStart = addDays(routeEnd, -3);
        Date refundSubmitEnd = addDays(routeEnd, -1);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRefundBillPage(any(RefundBillQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(Lists.newArrayList());
        Mockito.when(archiveColdQueryGateway.countRefundBill(any(RefundBillQuery.class), any(ArchiveQueryConfig.class)))
                .thenReturn(0L);

        QueryRefundBillDef def = buildDef();
        def.setTimeStart(routeStart);
        def.setTimeEnd(routeEnd);
        def.setRefundSubmitDatetimeStart(refundSubmitStart);
        def.setRefundSubmitDatetimeEnd(refundSubmitEnd);
        service.findByDef(def);

        ArgumentCaptor<RefundBillQuery> captor = ArgumentCaptor.forClass(RefundBillQuery.class);
        Mockito.verify(archiveColdQueryGateway)
                .findRefundBillPage(captor.capture(), anyInt(), anyInt(), any(ArchiveQueryConfig.class));

        RefundBillQuery query = captor.getValue();
        assertEquals(routeStart, query.getTimeStart());
        assertEquals(routeEnd, query.getTimeEnd());
        assertEquals(refundSubmitStart, query.getRefundSubmitDatetimeStart());
        assertEquals(refundSubmitEnd, query.getRefundSubmitDatetimeEnd());
    }

    private QueryRefundBillDef buildDef() {
        QueryRefundBillDef def = new QueryRefundBillDef();
        def.setUid("u-1");
        def.setPageNum(1);
        def.setPageSize(10);
        def.setQueryArchivedData(true);
        return def;
    }

    private Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }
}
