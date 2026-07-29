package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;
import com.alibaba.fastjson.JSON;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/8 17:31
 */
@Ignore
public class NegotiateControllerTest extends BaseUnitTest {

    @Autowired
    private NegotiateRepaymentController negotiateRepaymentController;

    @Test
    public void testNegotiateRepayTrialAmount() {
        String str = "{\"uid\":\"4dae8471-db26-4bf4-8d0d-8a44fcb8b7ea\",\"orderNo\":\"CH202312051000002\",\"handleId\":\"0123\",\"internalHandleId\":\"0d4eec05-d102-4be0-8d9f-210435252b7b\"}";
        NegotiateRepaymentTrialReq repaymentTrialReq = JSON.parseObject(str, NegotiateRepaymentTrialReq.class);
        NegotiateRepayTrialAmountResp response = negotiateRepaymentController.negotiateRepayTrialAmount(repaymentTrialReq);
        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testNegotiateRepayTrialPlan() {
        String str = "{\"uid\":\"4dae8471-db26-4bf4-8d0d-8a44fcb8b7ea\",\"orderNo\":\"CH202312051000002\",\"negotiateAmount\":100000,\"negotiateStage\":3,\"firstRepaymentDate\":1704527067858,\"handleId\":\"123\",\"internalHandleId\":\"0d4eec05-d102-4be0-8d9f-210435252b7b\"}";
        NegotiateRepaymentTrialReq repaymentTrialReq = JSON.parseObject(str, NegotiateRepaymentTrialReq.class);
        NegotiateRepayTrialResp response= negotiateRepaymentController.negotiateRepayTrialPlan(repaymentTrialReq);
        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testNegotiateRepayApply() {
        String str = "{\"uid\":\"4dae8471-db26-4bf4-8d0d-8a44fcb8b7ea\",\"orderNo\":\"CH202312051000002\",\"negotiateAmount\":100000,\"negotiateStage\":3,\"firstRepaymentDate\":1704527067858,\"handleId\":\"123";
        NegotiateRepayApplyReq req = JSON.parseObject(str, NegotiateRepayApplyReq.class);
        NegotiateRepayApplyResp response= negotiateRepaymentController.negotiateRepayApply(req);
        System.out.println(JSON.toJSONString(response));

    }

    @Test
    public void testNegotiateRepayConfirm() {
        String str = "{\"orderNo\":\"BT202204221000024\",\"uid\":\"ebce6256-4d1d-4b19-8bef-d32cd15e2ff1\",\"internalHandleId\":\"0d4eec05-d102-4be0-8d9f-210435252b7b\",\"handleId\":2410,\"negotiateAmount\":1246977,\"negotiateStage\":3,\"firstRepaymentDate\":1704528561433,\"bizSerial\":\"{% mock 'guid' %}\",\"leftAmount\":1246977,\"negotiateStagePlan\":[{\"leftAmount\":415659,\"repaymentDate\":1704528561433,\"stageNo\":1,\"totalAmount\":415659},{\"leftAmount\":415659,\"repaymentDate\":1707206961433,\"stageNo\":2,\"totalAmount\":415659},{\"leftAmount\":415659,\"repaymentDate\":1709712561433,\"stageNo\":3,\"totalAmount\":415659}]}";
        NegotiateRepayConfirmReq req = JSON.parseObject(str, NegotiateRepayConfirmReq.class);
        NegotiateRepayConfirmResp response= negotiateRepaymentController.negotiateRepayConfirm(req);
        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testNegotiateRepayCancel() {
        String str = "{\"bizSerial\":\"AdB5B5Fe-3eB2-2EB0-5264-34fDEAb9C8BF\"}";
        NegotiateRepayCancelReq req = JSON.parseObject(str, NegotiateRepayCancelReq.class);
        NegotiateRepayCancelResp response= negotiateRepaymentController.negotiateRepayCancel(req);
        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testNegotiateRepayQueryRecord() {
        String str = "{\"bizSerial\":\"AdB5B5Fe-3eB2-2EB0-5264-34fDEAb9C8BF\"}";
        NegotiateRepayQueryRecordReq req = JSON.parseObject(str, NegotiateRepayQueryRecordReq.class);
        NegotiateRepayQueryRecordResp response= negotiateRepaymentController.negotiateRepayQueryRecord(req);
        System.out.println(JSON.toJSONString(response));

    }

    @Test
    public void testNegotiateRepayBatchCancel() {
        String str = "{\"bizSerials\":[\"CH202311171000014\",\"BT202204221000024\",\"7B34E0Bf-c5B1-92BE-557C-C7AeffB8F1f3\",\"F87F79CA-9D8F-daec-8Eb0-FAcFc3b2CCB1\",\"fffffff\",\"F7DEB17b-E14F-17cd-F2b3-b67bE6eC33a0\"]}";
        NegotiateRepayBatchCancelReq req = JSON.parseObject(str, NegotiateRepayBatchCancelReq.class);
        NegotiateRepayBatchCancelResp response= negotiateRepaymentController.negotiateRepayBatchCancel(req);
        System.out.println(JSON.toJSONString(response));
    }




}
