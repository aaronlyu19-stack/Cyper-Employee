package cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy;

import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 还享花试算-请求参数
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:09 下午
 */
@Data
public class EnjoyTrailReq implements Serializable {

    private static final long serialVersionUID = 3506444465846780720L;

    @ApiModelProperty("交易类型 ORDER-订单，STMT-账单")
    private String tradeType;

    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("账单,数组格式：[\"2021-05\",\"2021-06\"]")
    private List<String> stmtNo;

    @ApiModelProperty("订单")
    private List<OrderInfo> orderInfoList;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private String deductTag;

    /**
     * 操作人员
     * 用于获取操作人所属部门的最小扣款金额配置
     */
    @ApiModelProperty("操作人员")
    private String operator;

    /**
     * 订单信息
     */
    @Data
    public static class OrderInfo {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("分期列表")
        private List<EnjoyOfflineRepayTrialReq.StagePlanInfo> stagePlanInfoList;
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
