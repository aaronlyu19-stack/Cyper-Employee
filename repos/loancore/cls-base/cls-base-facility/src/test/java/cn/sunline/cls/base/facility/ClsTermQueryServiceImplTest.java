package cn.sunline.cls.base.facility;

import cn.sunline.cls.base.facility.common.GrayUtilService;
import cn.sunline.cls.base.facility.query.TermGroupInquirer;
import cn.sunline.cls.base.facility.query.TermInquirer;
import cn.sunline.cls.base.facility.query.arch.impl.ClsTermQueryServiceImpl;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import javax.persistence.EntityManager;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * @author zfl
 * @date 2025/4/25 15:18
 */

@RunWith(MockitoJUnitRunner.class)
public class ClsTermQueryServiceImplTest extends BaseTest {
    @InjectMocks
    private ClsTermQueryServiceImpl clsTermQueryService;
    @Mock
    private GrayUtilService grayUtilService;
    @Mock
    private TermInquirer termInquirer;
    @Spy
    private TermGroupInquirer termGroupInquirer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(clsTermQueryService, "termGroupInquirer", termGroupInquirer);
        ReflectionTestUtils.setField(termGroupInquirer, "termInquirer", termInquirer);
    }

    @Test
    public void groupQueryClsTerms_IsGroupQueryTrue_ShouldReturnBatchedResults() {
        // 测试分批查询的情况
        List<String> termIds = Arrays.asList("1", "2", "3", "4", "5");
        ClsTerm clsTerm1 = new ClsTerm();
        clsTerm1.setTermId("1");
        ClsTerm clsTerm2 = new ClsTerm();
        clsTerm2.setTermId("2");
        ClsTerm clsTerm3 = new ClsTerm();
        clsTerm3.setTermId("3");
        ClsTerm clsTerm4 = new ClsTerm();
        clsTerm4.setTermId("4");
        ClsTerm clsTerm5 = new ClsTerm();
        clsTerm5.setTermId("5");

        List<ClsTerm> clsTermsBatch1 = Arrays.asList(clsTerm1, clsTerm2);
        List<ClsTerm> clsTermsBatch2 = Arrays.asList(clsTerm3, clsTerm4);
        List<ClsTerm> clsTermsBatch3 = Collections.singletonList(clsTerm5);

        when(grayUtilService.isGroupQuery(anyString(), anyInt())).thenReturn(true);
        when(grayUtilService.getSplitSize(anyString())).thenReturn(2);
        when(termInquirer.queryClsTermByTermIds(Arrays.asList("1", "2"))).thenReturn(clsTermsBatch1);
        when(termInquirer.queryClsTermByTermIds(Arrays.asList("3", "4"))).thenReturn(clsTermsBatch2);
        when(termInquirer.queryClsTermByTermIds(Collections.singletonList("5"))).thenReturn(clsTermsBatch3);

        List<ClsTerm> result = clsTermQueryService.groupQueryClsTerms(termIds);

        assertEquals(5, result.size());
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("1")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("2")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("3")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("4")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("5")));
    }

    @Test
    public void groupQueryClsTerms_IsGroupQueryTrue_BatchEmpty_ShouldReturnEmptyList() {
        // 测试分批查询时每批查询结果为空的情况
        List<String> termIds = Arrays.asList("1", "2", "3", "4", "5");

        when(grayUtilService.isGroupQuery(anyString(), anyInt())).thenReturn(true);
        when(grayUtilService.getSplitSize(anyString())).thenReturn(2);
        when(termInquirer.queryClsTermByTermIds(anyList())).thenReturn(Collections.emptyList());

        List<ClsTerm> result = clsTermQueryService.groupQueryClsTerms(termIds);

        assertTrue(result.isEmpty());
    }

    @Test
    public void groupQueryClsTerms_IsGroupQueryFalse_ShouldReturnSingleBatchResults() {
        // 测试一次性查询的情况
        List<String> termIds = Arrays.asList("1", "2", "3", "4", "5");
        ClsTerm clsTerm1 = new ClsTerm();
        clsTerm1.setTermId("1");
        ClsTerm clsTerm2 = new ClsTerm();
        clsTerm2.setTermId("2");
        ClsTerm clsTerm3 = new ClsTerm();
        clsTerm3.setTermId("3");
        ClsTerm clsTerm4 = new ClsTerm();
        clsTerm4.setTermId("4");
        ClsTerm clsTerm5 = new ClsTerm();
        clsTerm5.setTermId("5");
        List<ClsTerm> clsTerms = Arrays.asList(clsTerm1, clsTerm2, clsTerm3, clsTerm4, clsTerm5);

        when(grayUtilService.isGroupQuery(anyString(), anyInt())).thenReturn(false);
        when(termInquirer.queryClsTermByTermIds(termIds)).thenReturn(clsTerms);

        List<ClsTerm> result = clsTermQueryService.groupQueryClsTerms(termIds);

        assertEquals(5, result.size());
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("1")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("2")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("3")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("4")));
        assertTrue(result.stream().anyMatch(term -> term.getTermId().equals("5")));
    }

    @Test
    public void groupQueryClsTerms_IsGroupQueryFalse_SingleBatchEmpty_ShouldReturnEmptyList() {
        // 测试一次性查询结果为空的情况
        List<String> termIds = Arrays.asList("1", "2", "3", "4", "5");

        when(grayUtilService.isGroupQuery(anyString(), anyInt())).thenReturn(false);
        when(termInquirer.queryClsTermByTermIds(termIds)).thenReturn(Collections.emptyList());

        List<ClsTerm> result = clsTermQueryService.groupQueryClsTerms(termIds);

        assertTrue(result.isEmpty());
    }
}

