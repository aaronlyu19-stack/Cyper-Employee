package cn.sunline;

import cn.sunline.batch.exectorJob.DailyCutLogMonitorJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/8/16.
 */
@Ignore
public class DailyCutLogMonitorJobTest extends BaseTest{

    @Autowired
    private DailyCutLogMonitorJob dailyCutLogMonitorJob;

    @Test
    public void cutDayTriggerTest() {
        dailyCutLogMonitorJob.execute("1");
    }

    @Test
    public void dailyBatchTriggerTest() {
        dailyCutLogMonitorJob.execute("2");
    }

    @Test
    public void unArcuTriggerTest() {
        dailyCutLogMonitorJob.execute("3");
    }

    @Test
    public void allTriggerTest() {
        dailyCutLogMonitorJob.execute("all");
    }
}
