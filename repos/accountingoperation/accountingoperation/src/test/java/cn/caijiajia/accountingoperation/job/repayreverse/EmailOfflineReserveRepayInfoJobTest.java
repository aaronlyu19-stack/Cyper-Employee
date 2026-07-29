package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 系统未自动销账的预约信息发送邮件
 * @author: xiajiyun
 * @createDate: 2021-07-08 11:02 上午
 */
@Ignore
public class EmailOfflineReserveRepayInfoJobTest extends BaseUnitTest {

    @Autowired
    private EmailOfflineReserveRepayInfoJob emailOfflineReserveRepayInfoJob;

    @Ignore
    @Test
    public void process(){
        emailOfflineReserveRepayInfoJob.process(1);
    }
}
