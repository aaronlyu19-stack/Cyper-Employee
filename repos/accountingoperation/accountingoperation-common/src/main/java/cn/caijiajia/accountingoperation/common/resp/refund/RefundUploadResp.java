package cn.caijiajia.accountingoperation.common.resp.refund;

import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpSecondReasonType;
import cn.caijiajia.accountingoperation.common.resp.RefundOrderDetailResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/1/9 1:47 PM
 */
@Getter
@Setter
public class RefundUploadResp {

    @ApiModelProperty("上传数据数量")
    private Integer uploadSize;

    @ApiModelProperty("上传成功数据数量")
    private Integer successUploadSize;

    @ApiModelProperty("上传失败数据数量")
    private Integer errorUploadSize;

    @ApiModelProperty("上传失败原因明细")
    private List<String> errorDetail;

    @ApiModelProperty("退款分类")
    private String refundFirstReason;

    @ApiModelProperty("退款原因")
    private String refundSecondReason;

    @ApiModelProperty("上传成功订单明细")
    private List<RefundOrderDetailResp.RefundOrderDetail> refundOrderDetails;

    @ApiModelProperty("总可退金额")
    private Integer totalRefundableAmount;

    @ApiModelProperty("总已退金额")
    private Integer totalRefundedAmount;

    @ApiModelProperty("退款订单合计笔数")
    private Integer refundOrderNum;

    @ApiModelProperty("退款订单合计退款金额")
    private Integer refundTotalAmount;
}
