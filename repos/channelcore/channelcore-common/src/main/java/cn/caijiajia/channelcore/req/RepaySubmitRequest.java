package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.vo.UserCardInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 还款提交请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款提交请求")
public class RepaySubmitRequest {

    /**
     * 业务流水号
     */
    @ApiModelProperty("业务流水号")
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerial;

    /**
     * 用户id
     */
    @ApiModelProperty("uid")
    @NotBlank(message = "用户id不能为空")
    private String uid;

    /**
     * 订单信息
     */
    @Valid
    @ApiModelProperty("订单信息")
    @NotEmpty(message = "订单信息")
    private List<RepayOrderInfo> repayOrderInfoList;

    /**
     * 扣款单信息
     */
    @Valid
    @ApiModelProperty("扣款单信息")
    private DeductBillInfo deductBillInfo;

    /**
     * 扣款单信息列表
     */
    @Valid
    @ApiModelProperty("扣款单信息列表")
    private List<DeductBill> deductBillList;

    /**
     * 还款卡列表
     */
    @ApiModelProperty("还款卡列表")
    private UserCardInfoVo userCardInfoVo;

    /**
     * 还款申请时间
     * 使用场景：算费计算利息会使用，拿该字段和分期还款日比较
     */
    @ApiModelProperty("还款申请时间")
    private Date repayApplyTime;

    /**
     * 订单还款总金额
     * 使用场景：资金方扣（线上）必传，线下不传
     */
    @ApiModelProperty("本次还款总金额-资金方扣（线上）必传，线下不传")
    private Integer repayTotalAmount;

}
