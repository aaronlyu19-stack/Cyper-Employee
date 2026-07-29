package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/2/13 5:22 PM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductionAresSubmitResp {

    @ApiModelProperty("结果是否成功")
    private boolean result;

    @ApiModelProperty("订单提交结果")
    private List<OrderSubmitDetail> orderSubmitDetails;

    @ApiModelProperty("账单提交结果")
    private List<BillSubmitDetail> billSubmitDetails;

    @Getter
    @Setter
    public static class OrderSubmitDetail{

        @ApiModelProperty("结果是否成功")
        private boolean result;

        @ApiModelProperty("错误信息")
        private String msg;

        @ApiModelProperty("订单号")
        private String orderNo;
    }

    @Getter
    @Setter
    public static class BillSubmitDetail{

        @ApiModelProperty("结果是否成功")
        private boolean result;

        @ApiModelProperty("错误信息")
        private String msg;

        @ApiModelProperty("账单号")
        private String stmtNo;
    }
}
