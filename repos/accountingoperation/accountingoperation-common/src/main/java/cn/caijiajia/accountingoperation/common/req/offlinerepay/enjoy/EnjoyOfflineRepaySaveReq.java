package cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 还享花-账单-预约信息保存Req
 * @author: xiajiyun
 * @createDate: 2021-12-24 5:29 下午
 */
@Data
public class EnjoyOfflineRepaySaveReq implements Serializable {

    private static final long serialVersionUID = 201821535268158466L;

    /**
     * uid
     */
    @NotBlank(message = "uid不能为空")
    private String uid;

    /**
     * 应还金额
     */
    @NotNull(message = "应还金额不能为空")
    private String leftAmount;

    /**
     * 还款金额
     */
    @NotNull(message = "还款金额不能为空")
    private String repayAmount;

    /**
     * 账单号,格式: ["2022-01","2022-02"]
     */
    private List<String> stmtNoList;

    @ApiModelProperty(value = "是否部分还款：Y-是，N-否")
    private String parRepaymentFlag;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private String deductTag;

    @ApiModelProperty("交易类型 ORDER-订单，STMT-账单")
    private String tradeType;


    @ApiModelProperty("订单")
    private List<OrderInfo> orderInfoList;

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
