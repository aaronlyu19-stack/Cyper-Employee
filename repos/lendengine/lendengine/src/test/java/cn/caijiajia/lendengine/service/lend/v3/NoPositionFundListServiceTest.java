package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.lendengine.configuration.Configs;
import com.google.common.collect.ImmutableMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * {@link NoPositionFundListService} 单测（REQ-34839 暂无头寸资金列表 / 列表2）。
 */
@ExtendWith(MockitoExtension.class)
class NoPositionFundListServiceTest {

    /** 固定进件日期 2026-06-15，月份键固定为 2026-06，避免依赖当前时间。 */
    private static final Date APPLY_TIME =
            Date.from(LocalDate.of(2026, 6, 15).atStartOfDay(ZoneId.systemDefault()).toInstant());
    private static final String MONTH = "2026-06";

    @Mock
    private Configs configs;

    @InjectMocks
    private NoPositionFundListService service;

    @Test
    void calcNoPositionFundList_returnsMonthlyMinusHeadcountPassed() {
        when(configs.getMonthlyScheduleAssets())
                .thenReturn(ImmutableMap.of(MONTH, Arrays.asList("a1", "a2", "a3", "a3")));

        // 头寸通过 = {a2}，暂无头寸资金列表 = {a1, a3}
        List<String> noPositionFundList = service.calcNoPositionFundList(APPLY_TIME, Arrays.asList("a2"));

        assertThat(noPositionFundList).containsExactly("a1", "a3");
    }

    @Test
    void calcNoPositionFundList_emptyHeadcount_returnsAllMonthlyDistinct() {
        when(configs.getMonthlyScheduleAssets())
                .thenReturn(ImmutableMap.of(MONTH, Arrays.asList("a1", "a2", "a1")));

        List<String> noPositionFundList = service.calcNoPositionFundList(APPLY_TIME, Collections.emptyList());

        assertThat(noPositionFundList).containsExactly("a1", "a2");
    }

    @Test
    void calcNoPositionFundList_noMonthlyConfig_returnsEmpty() {
        when(configs.getMonthlyScheduleAssets()).thenReturn(null);

        List<String> noPositionFundList = service.calcNoPositionFundList(APPLY_TIME, Arrays.asList("a2"));

        assertThat(noPositionFundList).isEmpty();
    }

    @Test
    void getMonthlyScheduleAssets_nullConfig_returnsEmpty() {
        when(configs.getMonthlyScheduleAssets()).thenReturn(null);

        assertThat(service.getMonthlyScheduleAssets(MONTH)).isEmpty();
    }

    @Test
    void monthOf_formatsYearMonth() {
        assertThat(service.monthOf(APPLY_TIME)).isEqualTo(MONTH);
    }
}
