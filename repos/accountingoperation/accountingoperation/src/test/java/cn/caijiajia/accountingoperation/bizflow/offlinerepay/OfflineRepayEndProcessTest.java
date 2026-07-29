package cn.caijiajia.accountingoperation.bizflow.offlinerepay;
import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 线下还款结束-节点
 * @author: xiajiyun
 * @createDate: 2021-07-09 11:29 上午
 */
@Ignore
public class OfflineRepayEndProcessTest extends BaseUnitTest {

    @Autowired
    private OfflineRepayUnlockPaymentProcess offlineRepayEndProcess;

    @Test
    @Ignore
    public void process(){
        OfflineRepayReserveProcess offlineRepayReserveProcess= new OfflineRepayReserveProcess();
        offlineRepayReserveProcess.setReserveNo("HKYY2021070700003");
        offlineRepayReserveProcess.setMatchBankSerial("dsadsad,232");
        offlineRepayReserveProcess.setId(1L);

        OfflineRepayReserveContext context = new OfflineRepayReserveContext(offlineRepayReserveProcess, null);
        offlineRepayEndProcess.process(null, context);
    }


}
