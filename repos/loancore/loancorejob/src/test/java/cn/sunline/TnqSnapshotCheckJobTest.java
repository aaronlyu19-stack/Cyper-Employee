package cn.sunline;

import cn.sunline.batch.exectorJob.datamigrate.TnqSnapshotCheckJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 订单快照查询检查
 * </pre>
 * Created by wangtaotao on 2022/8/18.
 */
@Ignore
public class TnqSnapshotCheckJobTest extends BaseTest {

    @Autowired
    private TnqSnapshotCheckJob tnqSnapshotCheckJob;

    @Test
    public void tnqSnapshotCheck() {
        tnqSnapshotCheckJob.execute("CH202203101000049");
    }
}
