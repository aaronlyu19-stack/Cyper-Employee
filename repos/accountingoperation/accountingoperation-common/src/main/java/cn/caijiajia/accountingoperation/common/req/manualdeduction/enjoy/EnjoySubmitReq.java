package cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy;

import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 还享花扣款提交-请求参数
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:14 下午
 */
@Data
public class EnjoySubmitReq implements Serializable {

    private static final long serialVersionUID = -8312999503904224158L;

    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotNull(message = "扣款金额不能为空")
    @Min(1)
    @ApiModelProperty("最终扣款金额")
    private Integer deductAmount;

    @NotBlank(message = "扣款卡Id不能为空")
    @ApiModelProperty("扣款卡Id")
    private String deductCardId;

    @ApiModelProperty("账单,字段格式：yyyy-mm")
    private List<String> stmtNoList;

    @NotBlank(message = "是否客户要求不能为空")
    @ApiModelProperty("是否客户要求，Y:是；N：否")
    private String isRequired;

    @ApiModelProperty("发起人Id")
    private String operator;

    @ApiModelProperty("外部发起人Id")
    private String extraOperator;

    @ApiModelProperty("发起方")
    private String entrance;

    @ApiModelProperty("扣款编号")
    private String deductNo;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private String deductTag;

    @ApiModelProperty("交易类型 ORDER-订单，STMT-账单")
    private String tradeType;

    @ApiModelProperty("订单")
    private List<OrderInfo> orderInfoList;

    @ApiModelProperty("业务流水号")
    private String bizserial;



    /**
     * 订单信息
     */
    @Data
    public static class OrderInfo {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("分期列表")
        private List<StagePlanInfo> stagePlanInfoList;
    }

    /**
     * 分期列表
     */
    @Data
    public static class StagePlanInfo{

        @ApiModelProperty("分期计划号")
        private String stagePlanNo;

    }
}
