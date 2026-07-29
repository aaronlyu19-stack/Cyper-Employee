package cn.caijiajia.accountingoperation.rpc;

import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import cn.caijiajia.framework.rpc.BaseRpc;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AccountingRpc extends BaseRpc {


    @Value("${url.accountingoperation}")
    private String accountingoperationUrl;

    public static final String URI_FAIL_ORDER_ADJUST_SUCCESS = "/workOrders/status/%s";
    public static final String URI_REPAY_REVERSE_SUCCESS = "/repayReverse/workOrders/final/%s";
    public static final String URI_REPAY_REVERSE_WORK_ORDER = "/repayReverse/workOrders/%s";


    public void updateFailOrderAdjustStatus(String stageOrderNo) {
        this.getHttpClient().doGet(String.format(urlFrom(URI_FAIL_ORDER_ADJUST_SUCCESS), stageOrderNo));
    }

    /**
     * 更新还款冲销工单到最后状态
     * <p>
     * 供 loan 那边处理完成后调用
     */
    public void updateRepayReverseStatus(String workOrder) {
        this.getHttpClient().doGet(String.format(urlFrom(URI_REPAY_REVERSE_SUCCESS), workOrder));
    }

    public GetRepayReverseWorkOrderResp getRepayReverseWorkOrder(String workOrder) {
        final String response = this.getHttpClient().doGet(String.format(urlFrom(URI_REPAY_REVERSE_WORK_ORDER), workOrder));
        return JSON.parseObject(response, GetRepayReverseWorkOrderResp.class);
    }

    private String urlFrom(String uri) {
        return accountingoperationUrl + uri;
    }

}
