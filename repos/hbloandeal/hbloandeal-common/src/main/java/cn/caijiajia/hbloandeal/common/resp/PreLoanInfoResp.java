package cn.caijiajia.hbloandeal.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @ClassName PreLoanInfoResp
 * @Description 预借款流程信息
 * @Author 郭永康
 * @Date 2021/09/07 2:28 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "预借款流程信息返回参数")
public class PreLoanInfoResp {

    @ApiModelProperty("预借款流程信息列表")
    private List<PreLoanInfo> preLoanInfoList;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PreLoanInfo{
        @ApiModelProperty("uid")
        private String uid;

        @ApiModelProperty("id")
        private Integer id;

        @ApiModelProperty("借款流水(loanLifeToken)")
        private String lendToken;

        @ApiModelProperty("借款金额")
        private Integer requestedPrincipal;

        @ApiModelProperty("实际借款金额")
        private Integer actualPrincipal;

        @ApiModelProperty("授信额度不足/满额动支")
        private String principalDescription;

        @ApiModelProperty("动支金额策略（满额动支，用户输入金额）")
        private String principalStrategy;

        @ApiModelProperty("分期")
        private Integer stage;

        @ApiModelProperty("借款卡ID")
        private String lendCardId;

        @ApiModelProperty("还款卡ID")
        private String repayCardId;

        @ApiModelProperty("业务类型")
        private String businessType;

        @ApiModelProperty("优惠券ID")
        private String couponId;

        @ApiModelProperty("预借款、还呗无忧")
        private String lendType;

        @ApiModelProperty("放款资方")
        private String assetBank;

        @ApiModelProperty("放款产品")
        private String assetId;

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("用户状态（提交借款时的状态）")
        private String userStatus;

        @ApiModelProperty("预借款状态(INIT,PROCESSING,LEND_FAILED,LEND_SUCCESS)")
        private String status;

        @ApiModelProperty("借款失败原因（FAILED_BY_CARD_UNBIND/FAILED_BY_SUBMIT_PRE_LOAN/FAILED_BY_CREDIT_LIMIT/FAILED_BY_AUDIT_DENIED)")
        private String failReason;

        @ApiModelProperty("创建时间")
        private Date createdAt;

        @ApiModelProperty("更新时间")
        private Date updatedAt;

        @ApiModelProperty("借款卡号")
        private String lendCardNo;

        @ApiModelProperty("还款卡号")
        private String repayCardNo;

    }
}
