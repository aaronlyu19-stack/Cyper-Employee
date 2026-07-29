package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.GetChargeDetailsReq;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.consumer.AccountingoperationConsumer;
import cn.caijiajia.accountingoperation.common.resp.GetChargeDetailsResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2020-04-08 13:34
 */
@Ignore
public class RefundControllerTest extends BaseUnitTest {

    @Autowired
    private  RefundController refundController;

    @Autowired
    private AccountingoperationConsumer accountingoperationConsumer;


    @Autowired
    private ChargeUpController chargeUpController;

    @Test
    public void submitRefundChargeUp() {
        String str = "{\"orderNo\":\"BT20190426000029\",\"refundType\":\"COMPENSATION_REFUND\",\"refundFirstReason\":\"REFUND_COMPENSATION\",\"refundSecondReason\":\"REFUND_COMPENSATION_INTEREST\",\"refundReasonDetail\":\"投诉客户，严重抱怨，客户对公最后一期，福琪不能提前线下入账，协商退100.00元利息回建行卡（4057）内，请批准，谢谢\",\"attachmentNos\":[\"e3019f3d-a8a6-4389-a64a-dc22871ed602\"],\"accountReqs\":[{\"payeeName\":\"王福景\",\"amount\":100,\"payeeAccount\":\"6227003818210023671\",\"bank\":\"建设银行\"}]}";
        refundController.submitRefundChargeUp(JSON.parseObject(str, RefundChargeUpSubmitReq.class));
    }

    @Test
    public void passWorkOrder(){
        FlowplusWorkOrderMsg flowplusWorkOrderMsg = FlowplusWorkOrderMsg.builder()
                .orderType(WorkOrderTypeEnum.REFUND.name())
                .status(Constants.STATUS_APPROVED)
                .workOrderNo("d0c52a3d-e6a3-48cd-a77e-c95353b51eca")
                .orderNo("d0c52a3d-e6a3-48cd-a77e-c95353b51eca")
                .build();
        accountingoperationConsumer.receiveFlowplusMessage(flowplusWorkOrderMsg.toString());
    }


    @Test
    public void editChargeUpRecord(){
//        EditChargeUpRecordReq editChargeUpRecordReq = EditChargeUpRecordReq.builder()
////                .transDate("2020-06-01")
////                .transTime("2020-06-01")
////                .transAmount(100000)
////                .abstr("11111")
////                .paymentName("2222")
////                .channel("3333")
////                .bankSerial("4444")
////                .build();
////        chargeUpController.editChargeUpRecord(editChargeUpRecordReq);
        String str = "{\n" +
                "  \"transAmount\": \"\",\n" +
                "  \"remark\": \"好看\",\n" +
                "  \"channel\": \"\",\n" +
                "  \"chargeUpDateStart\": \"\",\n" +
                "  \"transDateEnd\": \"20200701\",\n" +
                "  \"paymentAccount\": \"\",\n" +
                "  \"transDateStart\": \"20190501\",\n" +
                "  \"abstr\": \"\",\n" +
                "  \"bankSerial\": \"\",\n" +
                "  \"paymentName\": \"\",\n" +
                "  \"chargeOffDateEnd\": \"\",\n" +
                "  \"status\": \"\",\n" +
                "  \"chargeOffDateStart\": \"\",\n" +
                "  \"chargeUpDateEnd\": \"\",\n" +
                "  \"currentPage\": 1,\n" +
                "  \"pageSize\": 10\n" +
                "}";
        GetChargeDetailsResp getChargeDetailsResp = chargeUpController.getChargeDetails(JSONObject.parseObject(str, GetChargeDetailsReq.class));
        System.out.println(JSONObject.toJSONString(getChargeDetailsResp));
    }

}