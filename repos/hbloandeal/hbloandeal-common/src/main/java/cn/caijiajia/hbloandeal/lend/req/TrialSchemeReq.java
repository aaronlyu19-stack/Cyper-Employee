package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.hbloandeal.common.enums.TrialInfoModifyReasonEnum;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import java.math.BigDecimal;

/**
 * 试算
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialSchemeReq {

    @ApiModelProperty("服务端上一次返回成功试算结果的试算请求信息")
    private TrialInfoBo lastTrialInfo;

    @ApiModelProperty("当前试算请求")
    private TrialInfoBo currentTrialInfo;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode(exclude = {"lendCardId","repayCardId", "uid"})
    public static class TrialInfoBo {

        @ApiModelProperty("借款场景")
        private String lendScene;

        @ApiModelProperty("用户id")
        private String uid;

        @ApiModelProperty("试算请求动因")
        private TrialInfoModifyReasonEnum trialInfoModifyReasonEnum;

        @NotEmpty(message = "借款金额不能为空！")
        @ApiModelProperty("借款金额")
        private Integer lendAmount;

        @NotEmpty(message = "期数不能为空")
        @ApiModelProperty("期数")
        private Integer stage;

        @NotEmpty(message = "业务类型不能为空")
        @ApiModelProperty("业务类型")
        private String businessType;

        @NotEmpty(message = "借款账户类型不能为空")
        @ApiModelProperty("借款账户类型")
        private String lendAccountType;

        @ApiModelProperty("还款方式")
        private String repaymentWayType;

        @ApiModelProperty("优惠券ID")
        private String couponId;

        @ApiModelProperty("是否使用优惠券")
        private boolean useCoupon;

        @ApiModelProperty("放款资方")
        private String banks;

        @ApiModelProperty("放款产品")
        private String assetIds;

        @ApiModelProperty("资方token")
        private String bankInfoToken;

        @ApiModelProperty("借款loanLifeToken")
        private String bizSerial;

        @ApiModelProperty("借款卡Id")
        private String lendCardId;

        @ApiModelProperty("资方仅支持储蓄卡放款")
        private Boolean useDebitCardLend;

        @ApiModelProperty("还款卡Id")
        private String repayCardId;

        @ApiModelProperty("借款生命周期")
        @NotEmpty(message = "借款-试算流程loanLifeToken不能为空")
        private String loanLifeToken;

        @ApiModelProperty("是否拆单的标记")
        private Boolean splitFlag = false;

        @ApiModelProperty("借款类型")
        private String lendType;

        @ApiModelProperty("计息方式")
        private String feeRateMethod;

        @ApiModelProperty("费率")
        private BigDecimal feeRate;

        @ApiModelProperty("全部借出标志")
        private boolean allLoanFlag = false;

        @ApiOperation("是否有优惠券Id")
        public boolean hasCouponId() {
            return StringUtils.isNotEmpty(this.couponId);
        }

        @ApiOperation("没有bankInfoToken")
        public boolean hasBankInfoToken() {
            return StringUtils.isNotEmpty(this.bankInfoToken);
        }

        @ApiOperation("正常借款流程（非拆单）")
        public boolean normalLendProcedure() {
            return this.splitFlag == null || !this.splitFlag;
        }

        public String getBanksOrNull() {
            return StringUtils.isNotEmpty(this.banks) ? banks.split(",")[0] : null;
        }

        public boolean isReRouteOrSplitOrder() {
            return StringUtils.isNotEmpty(this.bankInfoToken);
        }

    }
}
