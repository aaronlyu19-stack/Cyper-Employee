package cn.caijiajia.accountingoperation.common.msg;

import lombok.Data;

@Data
public class FlowplusBpmMsg {
    private String reason;
    private String status;
    private String orderNo;
    private String startName;
}
