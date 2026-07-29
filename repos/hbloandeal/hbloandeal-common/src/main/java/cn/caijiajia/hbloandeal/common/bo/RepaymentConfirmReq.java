package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.RepayLevel;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @ClassName RepaymentConfirmReq
 * @Author wangzhenbin
 * @Date 2019/7/10 11:37 AM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款确认请求参数")
public class RepaymentConfirmReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @NotBlank(message = "seqNo 不能为空")
    @ApiModelProperty("流水编号")
    private String seqNo;

    @NotBlank(message = "vcode 不能为空")
    @ApiModelProperty("动码")
    private String vCode;

    @ApiModelProperty("放款银行")
    private String bank;

    @ApiModelProperty("放款机构")
    private String assetId;

    @ApiModelProperty("卡ID")
    private String debitCardId;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("还款类型")
    private String repaymentType;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("分期或订单列表")
    private List<String> stagePlanNoList;

    @ApiModelProperty("还款级别")
    private RepayLevel repayLevel;

    @ApiModelProperty("打包还款token（包含）")
    private String repayToken;

    @ApiModelProperty("区分还享花")
    private String productType;

    @ApiModelProperty("溢缴款金额")
    private Integer overpaymentAmount;

    @ApiModelProperty("是否选中溢缴款")
    private boolean overpaymentSelected;

    @ApiModelProperty("发送动码场景")
    private String scene;

    @ApiModelProperty("折扣金额")
    private Integer discountAmount;

    @ApiModelProperty("用户选择还款方式")
    private String repayMethod;

    @ApiModelProperty("客户段IP")
    private String clientIp;

    @ApiModelProperty("还款提交是否是打包还款")
    private boolean packRepayment = false;

    @ApiModelProperty("优惠券ID(不使用返回0)")
    private String couponId;

    @ApiModelProperty("优惠券优惠金额")
    private Integer couponValue;

    @ApiModelProperty("优惠券优惠类型")
    private String couponType;

    @ApiModelProperty("账期列表")
    private List<String> billCycleList;

    @ApiModelProperty("信息采集事件")
    private String event;

    @ApiModelProperty("信息采集correlationId")
    private String correlationId;

    @ApiModelProperty("信息采集behaviorId")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    private String traceId;
}
