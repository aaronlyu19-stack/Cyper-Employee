package cn.sunline;

import cn.sunline.batch.exectorJob.datamigrate.ArchLoanInfoJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 订单归档数据任务
 * </pre>
 * Created by wangtaotao on 2022/3/7.
 */
@Ignore
public class ArchLoanInfoJobTest extends BaseTest {

    @Autowired
    private ArchLoanInfoJob archLoanInfoJob;

    /**
     * 归档订单
     */
    @Test
    public void archLoanInfo() {
        String externalData = "{ \"archType\":\"ARCH_LOAN\", \"nThread\":\"5\", \"limit\":500 }";
        archLoanInfoJob.execute(externalData);
    }

    /**
     * 归档用户
     */
    @Test
    public void archUser() {
        String externalData = "{ \"archType\":\"ARCH_USER\", \"nThread\":\"5\", \"limit\":500 }";
        archLoanInfoJob.execute(externalData);
    }

    /**
     * 删除已归档归档订单
     */
    @Test
    public void deleteLoanInfo() {
        String externalData = "{ \"archType\":\"DELETE_ARCHED_LOAN\", \"nThread\":\"5\", \"limit\":500 }";
        archLoanInfoJob.execute(externalData);
    }

    /**
     * 归档订单快照
     */
    @Test
    public void archLoanSnapshotInfo() {
        String externalData = "{ \"archType\":\"ARCH_LOAN_SNAPSHOT\", \"nThread\":\"5\", \"limit\":500 }";
        archLoanInfoJob.execute(externalData);
    }

    /**
     * 删除已归档归档订单
     */
    @Test
    public void deleteLoanSnapshotInfo() {
        String externalData = "{ \"archType\":\"DELETE_ARCHED_LOAN_SNAPSHOT\", \"nThread\":\"5\", \"limit\":500 }";
        archLoanInfoJob.execute(externalData);
    }

    /**
     * 删除已归档归档订单
     */
    @Test
    public void rollbackLoanInfo() {
        String externalData = "{\"archType\":\"ROLLBACK_ARCHED_LOAN\",\"billNos\":[\"CH202211211000025\",\"CH202211181000033\",\"CH202211181000017\"]}";
        archLoanInfoJob.execute(externalData);
    }
}
