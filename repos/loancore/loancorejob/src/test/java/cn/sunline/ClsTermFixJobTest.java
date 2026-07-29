package cn.sunline;

import cn.sunline.batch.exectorJob.ClsTermFixJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/2/22.
 */
@Ignore
public class ClsTermFixJobTest extends BaseTest {

    @Autowired
    private ClsTermFixJob clsTermFixJob;

    @Test
    public void repairExceedStatusJobTest(){
        clsTermFixJob.execute("REPAIR_EXCEED_STATUS");
    }

    @Test
    public void repairRepayJobTest() {
        clsTermFixJob.execute("REPAIR_REPAY");
    }

    @Test
    public void syncJobTest() {
        clsTermFixJob.execute("REPAIR");
    }
}
