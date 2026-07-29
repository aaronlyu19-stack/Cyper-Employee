package cn.caijiajia.accountingoperation.bo.offlinerepay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class OfflineRepayOrderInfoExtentBo {
    //提交docking订单号
    private String dockingBizSerial;
    //是否提前结清
    private Boolean earlySettle;
    //docking结果
    private String dockingResult;

    private String businessType;

    private String channel;

}
