package cn.sunline;

import cn.sunline.batch.exectorJob.datamigrate.DataMigrateJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 数据迁移任务单测
 * { "dataSource":"HIVE", "databaseName":"cas", "tableName":"cas_f_loan_snapshot_arch_data_coolingtower", "fields":"bat_no,uid,biz_key,lon_sts", "taskType":"ARCH_LOAN_SNAPSHOT" }
 * </pre>
 * Created by wangtaotao on 2022/8/17.
 */
@Ignore
public class DataMigrateJobTest extends BaseTest {

    @Autowired
    private DataMigrateJob dataMigrateJob;

    @Test
    public void testLoanSnapshotArchDataMigrate() {
        String externalData = "{ \"dataSource\":\"HIVE\", \"databaseName\":\"cas\", \"tableName\":\"cas_f_loan_snapshot_arch_data_coolingtower\", \"fields\":\"bat_no,uid,biz_key,lon_sts\", \"taskType\":\"ARCH_LOAN_SNAPSHOT\" }";
        dataMigrateJob.execute(externalData);
    }
}
