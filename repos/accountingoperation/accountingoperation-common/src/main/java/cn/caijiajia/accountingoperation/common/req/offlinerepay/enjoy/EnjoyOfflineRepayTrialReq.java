package cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy;

import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 还享花-账单-试算Req
 * @author: xiajiyun
 * @createDate: 2021-12-24 5:14 下午
 */
@Data
public class EnjoyOfflineRepayTrialReq implements Serializable {

    private static final long serialVersionUID = -6430511476866387834L;

    /**
     * 用户id
     */
    @NotBlank(message = "uid不能为空")
    private String uid;

    /**
     * 账单号,格式：["2022-01","2022-02"]
     */
    private List<String> stmtNo;

    @ApiModelProperty("交易类型 ORDER-订单，STMT-账单")
    private String tradeType;

    @ApiModelProperty("订单")
    private List<OrderInfo> orderInfoList;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private String deductTag;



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
