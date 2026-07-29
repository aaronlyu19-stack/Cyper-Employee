package cn.caijiajia.fundcore.job.repay;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.job.offlineRepay.CommonCompensatoryNotifyJob;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 测试贷后通知
 * @author wwy
 * @since 2025/11/18
 */
public class CommonCompensatoryNotifyJobTest extends BaseTest {

    @Autowired
    private CommonCompensatoryNotifyJob commonCompensatoryNotifyJob;

    @Test
    public void commonCompensatoryNotifyJobTest(){
        commonCompensatoryNotifyJob.execute("{\"bank\": \"VPFBCFC\", \"bizDate\": \"20260422-20260423\"}");
    }

}
