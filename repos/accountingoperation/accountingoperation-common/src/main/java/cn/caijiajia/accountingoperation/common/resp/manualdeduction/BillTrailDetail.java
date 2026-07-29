package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/12/12 16:01
 */
@Getter
@Setter
public class BillTrailDetail {

    @ApiModelProperty("结果是否成功")
    private boolean result = true;

    @ApiModelProperty("错误信息")
    private String msg;

    @ApiModelProperty("账单号")
    private String stmtNo;

    @ApiModelProperty("还款日")
    private Date pmtDueDate;

    @ApiModelProperty("逾期状态,O:逾期, N:当天到期，U:未到期")
    private String isOverDue;

    @ApiModelProperty("扣款订单信息")
    private List<TrailOrderInfo> orderInfos;
}
