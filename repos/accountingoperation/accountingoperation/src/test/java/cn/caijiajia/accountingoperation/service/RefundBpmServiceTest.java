package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.domain.Refund;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author yuyizhao
 */
@Ignore
public class RefundBpmServiceTest extends BaseTest {
    @Autowired
    private RefundBpmService refundBpmService;

    @Test
    @Ignore
    public void test(){
        ParameterThreadLocal.setUid("ea2ca543-3f1c-4eb3-86c2-7db3c0b57db5");
        Refund refund = new Refund();
        refund.setRefundSecondReasonName(RefundChargeUpFirstReasonType.REFUND_NORMAL.getDesc());
        refund.setRefundReasonDetail("********"+RefundChargeUpFirstReasonType.REFUND_NORMAL.getDesc()+"********");
        ProcessInstanceResp resp = refundBpmService.auditRequest(refund);
        System.out.println("*****");
    }
}
