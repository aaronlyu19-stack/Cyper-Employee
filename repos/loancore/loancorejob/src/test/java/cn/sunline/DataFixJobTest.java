package cn.sunline;

import cn.sunline.batch.exectorJob.datafix.DataFixJob;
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
public class DataFixJobTest extends BaseTest{

    @Autowired
    private DataFixJob dataFixJob;

    /**
     * 修复表uid
     */
    @Test
    public void fixUid(){
        String externalData = "{ \"fixType\":\"FIX_UID\", \"nThread\":\"5\", \"limit\":500 }";
        dataFixJob.execute(externalData);
    }

}
