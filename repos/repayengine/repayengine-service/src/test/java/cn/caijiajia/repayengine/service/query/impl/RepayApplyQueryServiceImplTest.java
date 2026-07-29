package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyStagePlanItemVo;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.domain.base.QueryStagePlanItemDef;
import cn.caijiajia.repayengine.repository.RepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenario;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenarioDecider;
import cn.caijiajia.repayengine.service.query.IRepayApplyStagePlanItemQueryService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * REQ-34526 RepayApplyArchiveQueryServiceImpl 单元测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class RepayApplyQueryServiceImplTest {

    @InjectMocks
    private RepayApplyQueryServiceImpl service;

    @Mock
    private ArchiveQueryScenarioDecider decider;

    @Mock
    private RepayApplyRepository repository;

    @Mock
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Mock
    private IRepayApplyStagePlanItemQueryService stagePlanItemArchiveQueryService;

    @Mock
    private Configs configs;

    @Mock
    private RedisService redisService;

    @Before
    public void setUp() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(300L);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        ReflectionTestUtils.setField(service, "archiveQueryExecutor", directExecutor());
    }

    @Test
    public void hotOnly_queriesHotOnly() {
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.HOT_ONLY);
        Mockito.when(repository.findHotPage(any(RepayApplyQuery.class), anyInt(), anyInt()))
                .thenReturn(buildList(3));
        Mockito.when(repository.countHot(any(RepayApplyQuery.class))).thenReturn(15L);

        PagingResult<RepayApplyVo> result = service.findByDef(buildDef());

        assertEquals(3, result.getRecords().size());
        assertEquals(15L, result.getRecordCount());
        Mockito.verify(archiveColdQueryGateway, Mockito.never())
                .findRepayApplyPage(any(RepayApplyQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class));
    }

    @Test
    public void coldOnly_queriesColdOnly() {
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(buildList(2));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(7L);

        PagingResult<RepayApplyVo> result = service.findByDef(buildDef());

        assertEquals(2, result.getRecords().size());
        assertEquals(7L, result.getRecordCount());
        Mockito.verify(redisService).setStringSeconds(anyString(), anyString(), anyLong());
        Mockito.verify(repository, Mockito.never())
                .findHotPage(any(RepayApplyQuery.class), anyInt(), anyInt());
    }

    @Test(expected = RuntimeException.class)
    public void coldOnlyPageSizeExceedingArchiveLimit_throwsClientException() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(300L);
        config.setMaxArchivePageSize(100);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);

        QueryRepayApplyDef def = buildDef();
        def.setPageSize(101);

        service.findByDef(def);
    }

    @Test
    public void merged_sumsCountsAndMerges() {
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.MERGED);
        Mockito.when(repository.findHotPage(any(RepayApplyQuery.class), eq(0), anyInt()))
                .thenReturn(buildList(5));
        Mockito.when(repository.countHot(any(RepayApplyQuery.class))).thenReturn(5L);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), eq(0), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(buildList(3));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(3L);

        PagingResult<RepayApplyVo> result = service.findByDef(buildDef());

        assertEquals(8L, result.getRecordCount());
    }

    @Test
    public void merged_deduplicatesByIdAndKeepsHotRecord() {
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.MERGED);
        Mockito.when(repository.findHotPage(any(RepayApplyQuery.class), eq(0), anyInt()))
                .thenReturn(Lists.newArrayList(buildApply(100L, "hot")));
        Mockito.when(repository.countHot(any(RepayApplyQuery.class))).thenReturn(1L);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), eq(0), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(Lists.newArrayList(buildApply(100L, "cold")));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(1L);

        PagingResult<RepayApplyVo> result = service.findByDef(buildDef());

        assertEquals(1, result.getRecords().size());
        assertEquals("hot", result.getRecords().get(0).getRepayApplyNo());
    }

    @Test
    public void merged_splitsHotAndColdTimeRangesByRetentionBoundary() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setHotRetentionDays(90);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.MERGED);
        Mockito.when(repository.findHotPage(any(RepayApplyQuery.class), eq(0), anyInt()))
                .thenReturn(Lists.newArrayList());
        Mockito.when(repository.countHot(any(RepayApplyQuery.class))).thenReturn(0L);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), eq(0), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(Lists.newArrayList());
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(0L);

        Date boundary = boundaryDate(90);
        Date requestStart = addDays(boundary, -10);
        Date requestEnd = addDays(boundary, 1);
        QueryRepayApplyDef def = buildDef();
        def.setTimeStart(requestStart);
        def.setTimeEnd(requestEnd);

        service.findByDef(def);

        ArgumentCaptor<RepayApplyQuery> hotCaptor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        ArgumentCaptor<RepayApplyQuery> coldCaptor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        Mockito.verify(repository).findHotPage(hotCaptor.capture(), eq(0), anyInt());
        Mockito.verify(archiveColdQueryGateway).findRepayApplyPage(coldCaptor.capture(), eq(0), anyInt(), any(ArchiveQueryConfig.class));

        assertEquals(boundary, hotCaptor.getValue().getTimeStart());
        assertEquals(requestEnd, hotCaptor.getValue().getTimeEnd());
        assertEquals(requestStart, coldCaptor.getValue().getTimeStart());
        assertEquals(boundary.getTime() - 1L, coldCaptor.getValue().getTimeEnd().getTime());
    }

    @Test
    public void mergedStageOrderNo_setsMatchNoneWhenOneSideReverseLookupIsEmpty() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setHotRetentionDays(90);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Date boundary = boundaryDate(90);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.MERGED);
        Mockito.when(stagePlanItemArchiveQueryService.findAllByDef(any(QueryStagePlanItemDef.class)))
                .thenAnswer(invocation -> {
                    QueryStagePlanItemDef stageDef = invocation.getArgument(0);
                    if (!stageDef.getTimeStart().before(boundary)) {
                        RepayApplyStagePlanItemVo item = new RepayApplyStagePlanItemVo();
                        item.setRepayApplyNo("apply-hot");
                        RepayApplyStagePlanItemVo emptyItem = new RepayApplyStagePlanItemVo();
                        emptyItem.setRepayApplyNo("");
                        return Lists.newArrayList(item, emptyItem);
                    }
                    return Lists.newArrayList();
                });
        Mockito.when(repository.findHotPage(any(RepayApplyQuery.class), eq(0), anyInt()))
                .thenReturn(Lists.newArrayList(buildApply(1L, "apply-hot")));
        Mockito.when(repository.countHot(any(RepayApplyQuery.class))).thenReturn(1L);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), eq(0), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(Lists.newArrayList());
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(0L);

        QueryRepayApplyDef def = buildDef();
        def.setStageOrderNo("stage-1");
        def.setTimeStart(addDays(boundary, -10));
        def.setTimeEnd(addDays(boundary, 1));

        PagingResult<RepayApplyVo> result = service.findByDef(def);

        ArgumentCaptor<RepayApplyQuery> hotCaptor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        ArgumentCaptor<RepayApplyQuery> coldCaptor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        Mockito.verify(repository).findHotPage(hotCaptor.capture(), eq(0), anyInt());
        Mockito.verify(archiveColdQueryGateway).findRepayApplyPage(coldCaptor.capture(), eq(0), anyInt(), any(ArchiveQueryConfig.class));

        assertEquals(Lists.newArrayList("apply-hot"), hotCaptor.getValue().getRepayApplyNoList());
        assertEquals(Boolean.TRUE, coldCaptor.getValue().getMatchNone());
        assertEquals(1L, result.getRecordCount());
    }

    @Test
    public void archivedQueryWithOnlyEndTime_fillsStartTimeForRepositoryQuery() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setDefaultArchiveTimeRangeEnabled(true);
        config.setDefaultArchiveTimeRangeDays(30);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(buildList(1));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(1L);

        QueryRepayApplyDef def = buildDef();
        Date end = new Date();
        def.setTimeStart(null);
        def.setTimeEnd(end);

        service.findByDef(def);

        ArgumentCaptor<RepayApplyQuery> captor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        Mockito.verify(archiveColdQueryGateway).findRepayApplyPage(captor.capture(), anyInt(), anyInt(), any(ArchiveQueryConfig.class));
        assertNotNull(captor.getValue().getTimeStart());
        assertEquals(end, captor.getValue().getTimeEnd());
        assertEquals(addDays(end, -30), captor.getValue().getTimeStart());
    }

    @Test
    public void archivedQueryWithOnlyStartTime_fillsEndTimeWithNow() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setDefaultArchiveTimeRangeEnabled(true);
        config.setDefaultArchiveTimeRangeDays(30);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(buildList(1));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(1L);

        QueryRepayApplyDef def = buildDef();
        Date start = addDays(new Date(), -60);
        long before = System.currentTimeMillis();
        def.setTimeStart(start);
        def.setTimeEnd(null);

        service.findByDef(def);

        ArgumentCaptor<RepayApplyQuery> captor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        Mockito.verify(archiveColdQueryGateway).findRepayApplyPage(captor.capture(), anyInt(), anyInt(), any(ArchiveQueryConfig.class));
        assertEquals(start, captor.getValue().getTimeStart());
        assertNotNull(captor.getValue().getTimeEnd());
        assertTimeBetween(captor.getValue().getTimeEnd(), before, System.currentTimeMillis());
    }

    @Test
    public void archivedQueryWithoutTime_fillsDefaultRecentRange() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(0L);
        config.setDefaultArchiveTimeRangeEnabled(true);
        config.setDefaultArchiveTimeRangeDays(30);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.COLD_ONLY);
        Mockito.when(archiveColdQueryGateway.findRepayApplyPage(any(RepayApplyQuery.class), anyInt(), anyInt(), any(ArchiveQueryConfig.class)))
                .thenReturn(buildList(1));
        Mockito.when(archiveColdQueryGateway.countRepayApply(any(RepayApplyQuery.class), any(ArchiveQueryConfig.class))).thenReturn(1L);

        QueryRepayApplyDef def = buildDef();
        long before = System.currentTimeMillis();
        def.setTimeStart(null);
        def.setTimeEnd(null);

        service.findByDef(def);

        ArgumentCaptor<RepayApplyQuery> captor = ArgumentCaptor.forClass(RepayApplyQuery.class);
        Mockito.verify(archiveColdQueryGateway).findRepayApplyPage(captor.capture(), anyInt(), anyInt(), any(ArchiveQueryConfig.class));
        assertNotNull(captor.getValue().getTimeStart());
        assertNotNull(captor.getValue().getTimeEnd());
        assertTimeBetween(captor.getValue().getTimeEnd(), before, System.currentTimeMillis());
        assertEquals(addDays(captor.getValue().getTimeEnd(), -30), captor.getValue().getTimeStart());
    }

    @Test(expected = RuntimeException.class)
    public void mergedQueryExceedingFetchLimit_throwsClientException() {
        ArchiveQueryConfig config = new ArchiveQueryConfig();
        config.setArchiveQueryTimeoutMs(5000L);
        config.setArchiveCacheTtlSeconds(300L);
        config.setMaxArchivePageSize(100);
        config.setMaxMergeFetchSize(20);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
        Mockito.when(decider.decideArchiveQueryScenario(any(), any(), any(), anyString(), any(ArchiveQueryConfig.class)))
                .thenReturn(ArchiveQueryScenario.MERGED);

        QueryRepayApplyDef def = buildDef();
        def.setPageNum(3);
        def.setPageSize(10);

        service.findByDef(def);
    }

    /**
     * 构建默认还款申请查询入参。
     *
     * @return 还款申请查询入参
     */
    private QueryRepayApplyDef buildDef() {
        QueryRepayApplyDef def = new QueryRepayApplyDef();
        def.setUid("u-1");
        def.setPageNum(1);
        def.setPageSize(10);
        def.setQueryArchivedData(true);
        return def;
    }

    /**
     * 构建指定数量的还款申请记录列表。
     *
     * @param n 记录数量
     * @return 还款申请记录列表
     */
    private List<TRepayApply> buildList(int n) {
        List<TRepayApply> list = Lists.newArrayList();
        for (int i = 0; i < n; i++) {
            list.add(buildApply((long) i, "apply-" + i));
        }
        return list;
    }

    /**
     * 构建还款申请记录。
     *
     * @param id 主键 id
     * @param repayApplyNo 还款申请单号
     * @return 还款申请记录
     */
    private TRepayApply buildApply(Long id, String repayApplyNo) {
        TRepayApply t = new TRepayApply();
        t.setId(id);
        t.setRepayApplyNo(repayApplyNo);
        t.setCreateAt(new Date(System.currentTimeMillis() - id * 1000L));
        return t;
    }

    private ThreadPoolTaskExecutor directExecutor() {
        return new ThreadPoolTaskExecutor() {
            @Override
            public void execute(Runnable task) {
                task.run();
            }
        };
    }

    private Date boundaryDate(int hotRetentionDays) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -hotRetentionDays);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    private void assertTimeBetween(Date actual, long startInclusive, long endInclusive) {
        assertNotNull(actual);
        long actualTime = actual.getTime();
        if (actualTime < startInclusive || actualTime > endInclusive) {
            throw new AssertionError("time " + actual + " not in [" + new Date(startInclusive) + ", " + new Date(endInclusive) + "]");
        }
    }
}
