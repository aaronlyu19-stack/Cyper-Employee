package cn.caijiajia.repayengine.service.query;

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

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * REQ-34526 ArchiveQueryScenarioDecider 单元测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class ArchiveQueryScenarioDeciderTest {

    @InjectMocks
    private ArchiveQueryScenarioDecider decider;

    @Mock
    private Configs configs;

    private ArchiveQueryConfig config;

    @Before
    public void setUp() {
        config = new ArchiveQueryConfig();
        config.setArchiveQuerySwitch(true);
        config.setHotRetentionDays(90);
        config.setArchiveQueryUidGrayPrefixes(Lists.newArrayList("u-white"));
        Mockito.when(configs.getArchiveQueryConfig()).thenReturn(config);
    }

    @Test
    public void switchOff_returnsHotOnly() {
        config.setArchiveQuerySwitch(false);
        assertEquals(ArchiveQueryScenario.HOT_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(200), daysAgo(150), "u-white-001"));
    }

    @Test
    public void queryArchivedFalseWithoutTime_returnsHotOnly() {
        assertEquals(ArchiveQueryScenario.HOT_ONLY,
                decider.decideArchiveQueryScenario(false, null, null, "u-white-001"));
    }

    @Test
    public void queryArchivedFalseWithTime_keepsTimeRouting() {
        assertEquals(ArchiveQueryScenario.COLD_ONLY,
                decider.decideArchiveQueryScenario(false, daysAgo(200), daysAgo(150), "u-white-001"));
    }

    @Test
    public void notInGrayPrefixes_returnsHotOnly() {
        assertEquals(ArchiveQueryScenario.HOT_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(200), daysAgo(150), "u-other-001"));
    }

    @Test
    public void timeEndBeforeBoundary_returnsColdOnly() {
        assertEquals(ArchiveQueryScenario.COLD_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(200), daysAgo(150), "u-white-001"));
    }

    @Test
    public void timeStartAfterBoundary_returnsHotOnly() {
        assertEquals(ArchiveQueryScenario.HOT_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(10), daysAgo(1), "u-white-001"));
    }

    @Test
    public void spanningBoundary_returnsMerged() {
        assertEquals(ArchiveQueryScenario.MERGED,
                decider.decideArchiveQueryScenario(true, daysAgo(180), daysAgo(30), "u-white-001"));
    }

    @Test
    public void boundaryDateBelongsToHot() {
        assertEquals(ArchiveQueryScenario.HOT_ONLY,
                decider.decideArchiveQueryScenario(true, boundaryStart(), daysAgo(1), "u-white-001"));
    }

    @Test
    public void beforeBoundaryDateBelongsToCold() {
        assertEquals(ArchiveQueryScenario.COLD_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(200), oneMillisecondBeforeBoundary(), "u-white-001"));
    }

    @Test
    public void emptyGrayPrefixes_allowsAll() {
        config.setArchiveQueryUidGrayPrefixes(Lists.newArrayList());
        assertEquals(ArchiveQueryScenario.COLD_ONLY,
                decider.decideArchiveQueryScenario(true, daysAgo(200), daysAgo(150), "any-uid"));
    }

    private static Date daysAgo(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -days);
        return c.getTime();
    }

    private static Date boundaryStart() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -90);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    private static Date oneMillisecondBeforeBoundary() {
        Calendar c = Calendar.getInstance();
        c.setTime(boundaryStart());
        c.add(Calendar.MILLISECOND, -1);
        return c.getTime();
    }
}
