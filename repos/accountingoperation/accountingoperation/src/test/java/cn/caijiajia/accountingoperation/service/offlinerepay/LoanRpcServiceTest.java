package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author yuyizhao
 */
@Ignore
public class LoanRpcServiceTest extends BaseTest {
    @Autowired
    private LoanRpcService loanRpcService;

    @Test
    @Ignore
    public void getStagePlan(){
        List<OfflineStagePlanResp> stagePlan = loanRpcService.getStagePlan(new String[]{"BT201904250000150300"}, false);
        System.out.println("BT201904250000150300");
    }
}
