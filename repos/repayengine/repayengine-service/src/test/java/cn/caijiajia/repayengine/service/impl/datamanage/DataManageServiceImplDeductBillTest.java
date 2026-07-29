package cn.caijiajia.repayengine.service.impl.datamanage;

import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenarioDecider;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

/**
 * DataManage 扣款单批量查询参数保护测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class DataManageServiceImplDeductBillTest {

    @InjectMocks
    private DataManageServiceImpl dataManageService;

    @Mock
    private Configs configs;

    @Mock
    private ArchiveQueryScenarioDecider archiveQueryScenarioDecider;

    @Mock
    private IDeductBillService deductBillService;

    @Mock
    private ThreadPoolTaskExecutor deductBillQueryExecutor;

    @Mock
    private DataManageDualReadVerifyService dualReadVerifyService;

    @Before
    public void setUp() {
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(new ArchiveQueryConfig());
        Mockito.when(configs.getQueryDeductBillByRepayApplyNoLimitSize()).thenReturn(10);
        Mockito.when(configs.getLqueryDeductBillWaitMilliSeconds()).thenReturn(100L);
        Mockito.when(archiveQueryScenarioDecider.useNewQueryLogic(anyString())).thenReturn(false);
    }

    @Test
    public void queryDeductBill_repayApplyNoListExceedsLimit_throwsBeforeAsyncQuery() {
        QueryDeductBillDef def = buildDef();
        def.setRepayApplyNoList(Lists.newArrayList(
                "RA01", "RA02", "RA03", "RA04", "RA05", "RA06", "RA07", "RA08", "RA09", "RA10", "RA11"));

        try {
            dataManageService.queryDeductBill(def);
            fail("expected repayApplyNoList size limit exception");
        } catch (RuntimeException expected) {
            Mockito.verify(deductBillQueryExecutor, Mockito.never()).execute(any(Runnable.class));
            Mockito.verify(deductBillService, Mockito.never()).getByDef(any(QueryDeductBillDef.class));
        }
    }

    @Test
    public void queryDeductBill_repayApplyNoListContainsBlank_ignoresBlankWithoutTimeout() {
        QueryDeductBillDef def = buildDef();
        def.setRepayApplyNoList(Lists.newArrayList("RA01", ""));
        PagingResult<DeductBillVo> emptyResult = new PagingResult<>();
        emptyResult.setRecords(Lists.newArrayList());
        Mockito.when(deductBillService.getByDef(any(QueryDeductBillDef.class))).thenReturn(emptyResult);
        doAnswer(invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(deductBillQueryExecutor).execute(any(Runnable.class));

        dataManageService.queryDeductBill(def);

        Mockito.verify(deductBillQueryExecutor, Mockito.times(1)).execute(any(Runnable.class));
        Mockito.verify(deductBillService, Mockito.times(1)).getByDef(any(QueryDeductBillDef.class));
    }

    private QueryDeductBillDef buildDef() {
        QueryDeductBillDef def = new QueryDeductBillDef();
        def.setUid("34526000-0000-4000-8000-000000000002");
        def.setPageNum(1);
        def.setPageSize(20);
        def.setQueryArchivedData(false);
        return def;
    }
}
