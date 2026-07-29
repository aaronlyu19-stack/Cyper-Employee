package cn.caijiajia.repayengine.service.query.cold;

import cn.caijiajia.repayengine.repository.DeductBillRepository;
import cn.caijiajia.repayengine.repository.RebateBillRepository;
import cn.caijiajia.repayengine.repository.RefundBillRepository;
import cn.caijiajia.repayengine.repository.RepayApplyRepository;
import cn.caijiajia.repayengine.repository.RepayApplyStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.RepaymentStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * REQ-34526 ArchiveColdQueryGateway 单元测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class ArchiveColdQueryGatewayImplTest {

    @InjectMocks
    private ArchiveColdQueryGatewayImpl gateway;

    @Mock
    private Configs configs;

    @Mock
    private RepayApplyRepository repayApplyRepository;

    @Mock
    private RepayApplyStagePlanItemRepository repayApplyStagePlanItemRepository;

    @Mock
    private DeductBillRepository deductBillRepository;

    @Mock
    private RepaymentStagePlanItemRepository repaymentStagePlanItemRepository;

    @Mock
    private RefundBillRepository refundBillRepository;

    @Mock
    private RebateBillRepository rebateBillRepository;

    private ArchiveQueryConfig config;

    private Date timeStart;

    private Date timeEnd;

    @Before
    public void setUp() {
        config = new ArchiveQueryConfig();
        timeStart = new Date(1704067200000L);
        timeEnd = new Date(1704153600000L);
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
    }

    @Test
    public void coldMysql_routesToExistingRepository() {
        config.setArchiveDatasourceType("COLD_MYSQL");
        List<TRepayApply> expected = Lists.newArrayList(new TRepayApply());
        Mockito.when(repayApplyRepository.findColdPage(any(RepayApplyQuery.class), anyInt(), anyInt()))
                .thenReturn(expected);

        List<TRepayApply> actual = gateway.findRepayApplyPage(requiredRepayApplyQuery(), 0, 10);

        assertEquals(expected, actual);
        Mockito.verify(repayApplyRepository).findColdPage(any(RepayApplyQuery.class), anyInt(), anyInt());
        Mockito.verify(repayApplyRepository, Mockito.never())
                .findStarRocksPage(any(RepayApplyQuery.class), anyInt(), anyInt());
    }

    @Test
    public void starrocks_routesToStarRocksRepository() {
        config.setArchiveDatasourceType("STARROCKS");
        List<TRepayApply> expected = Lists.newArrayList(new TRepayApply());
        Mockito.when(repayApplyRepository.findStarRocksPage(any(RepayApplyQuery.class), anyInt(), anyInt()))
                .thenReturn(expected);

        List<TRepayApply> actual = gateway.findRepayApplyPage(requiredRepayApplyQuery(), 0, 10);

        assertEquals(expected, actual);
        Mockito.verify(repayApplyRepository).findStarRocksPage(any(RepayApplyQuery.class), anyInt(), anyInt());
        Mockito.verify(repayApplyRepository, Mockito.never())
                .findColdPage(any(RepayApplyQuery.class), anyInt(), anyInt());
    }

    @Test
    public void nullDatasourceType_defaultsToColdMysql() {
        config.setArchiveDatasourceType(null);
        Mockito.when(repayApplyRepository.countCold(any(RepayApplyQuery.class))).thenReturn(3L);

        assertEquals(3L, gateway.countRepayApply(requiredRepayApplyQuery()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidDatasourceType_throwsConfigError() {
        config.setArchiveDatasourceType("ONESERVICE");

        gateway.countRepayApply(requiredRepayApplyQuery());
    }

    @Test(expected = RuntimeException.class)
    public void missingRequiredColdCondition_throwsRequestError() {
        config.setArchiveDatasourceType("COLD_MYSQL");

        gateway.countRepayApply(new RepayApplyQuery());
    }

    @Test
    public void matchNone_returnsEmptyWithoutQueryingColdSource() {
        config.setArchiveDatasourceType("STARROCKS");
        RepayApplyQuery query = requiredRepayApplyQuery();
        query.setMatchNone(true);

        assertTrue(gateway.findRepayApplyPage(query, 0, 10).isEmpty());
        assertEquals(0L, gateway.countRepayApply(query));
        Mockito.verify(repayApplyRepository, Mockito.never())
                .findStarRocksPage(any(RepayApplyQuery.class), anyInt(), anyInt());
        Mockito.verify(repayApplyRepository, Mockito.never())
                .findColdPage(any(RepayApplyQuery.class), anyInt(), anyInt());
    }

    /**
     * 构造满足冷存查询必填条件的还款申请查询入参。
     * 冷存查询要求 uid、开始时间和结束时间同时存在，单测默认使用该对象验证路由行为。
     *
     * @return 满足冷存必填条件的查询入参
     */
    private RepayApplyQuery requiredRepayApplyQuery() {
        RepayApplyQuery query = new RepayApplyQuery();
        query.setUid("1000001");
        query.setTimeStart(timeStart);
        query.setTimeEnd(timeEnd);
        return query;
    }
}
