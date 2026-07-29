package cn.caijiajia.accountingoperation.manualdeduct;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.RepayResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.SettleTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.suning.SuningService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2022-03-30.
 */
@Ignore
public class SuningTest {

    @Autowired
    private SuningService suningService;

    @Ignore
    @Test
    public void suningQuery_test() {
        SuningQueryAllReq suningQueryAllReq = new SuningQueryAllReq();
        //suningQueryAllReq.setUid("291d919d-fc9d-408b-ab47-162050387103");
        suningQueryAllReq.setOperator("刘乃淳1136");
        // suningQueryAllReq.setSubmitDate("2021-08-18");
        suningService.suningQuery(suningQueryAllReq);
    }

    @Ignore
    @Test
    public void suningOrderQuery_test() {
        SuningOrderQueryReq suningOrderQueryReq = new SuningOrderQueryReq();
        suningOrderQueryReq.setUid("a7e1c959-01f9-49cf-b27e-ec10465a22f3");
        suningService.suningOrderQuery(suningOrderQueryReq);
    }

    @Ignore
    @Test
    public void suningSubmit_test() {
        SuningSubmitReq suningSubmitReq = new SuningSubmitReq();
        suningSubmitReq.setOrderNo("CH202204081000041");
        suningSubmitReq.setSettleType(SettleTypeEnum.EARLY_SETTLE.name());
        suningSubmitReq.setTransferName("转账人");
        suningSubmitReq.setTransferCardNo("85e3da5a-fc80-4158-8742-86c0b1060d3d");
        suningSubmitReq.setTransferAmount(new Double(2000.34));
        suningSubmitReq.setOperator("test_001");
        suningService.suningSubmit(suningSubmitReq);
    }
}
