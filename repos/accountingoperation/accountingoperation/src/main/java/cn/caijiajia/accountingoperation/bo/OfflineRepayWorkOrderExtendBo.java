package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

@Data
public class OfflineRepayWorkOrderExtendBo {
    /*** trade order 的订单号 ***/
    private String submitTradeNo;
    /*** re 的订单号 ***/
    private String reTransSerial;
    //是否是提前结清
    private Boolean isEarlyRepay;
}
