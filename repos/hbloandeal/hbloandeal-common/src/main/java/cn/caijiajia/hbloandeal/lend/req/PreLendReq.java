package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotBlank;

/**
 * 借款提交
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendReq {

    private String uid;

    private String sessionId;
    @NotBlank
    @ApiModelProperty("分期数")
    private Integer stage;

    @NotBlank
    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("借款账户类型")
    private String lendAccountType;

    @NotBlank
    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @NotBlank
    @ApiModelProperty("还款方式")
    private String repaymentType;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("放款资金方")
    private String banks;

    @ApiModelProperty("放款产品")
    private String assetIds;

    @ApiModelProperty("优惠券")
    private String couponId;

    @ApiModelProperty("资方token")
    private String bankInfoToken;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("是否已经人脸识别")
    private boolean faceIdentified = false;

    @ApiModelProperty("是否已经同意人行协议")
    private boolean agreePbcAgreement = false;

    @ApiModelProperty("是否是排队借款")
    private boolean queueLoan = false;

    public void check() {
        if (StringUtils.isEmpty(this.lendCardId)) {
            throw new CjjClientException(ErrorResponseConstants.HAS_NO_CREDIT_CARD_ID_CODE,
                    ErrorResponseConstants.HAS_NO_CREDIT_CARD_ID_MSG);
        }
        if (StringUtils.isEmpty(this.repayCardId)) {
            throw new CjjClientException(ErrorResponseConstants.HAS_NO_DEBIT_CARD_ID_CODE,
                    ErrorResponseConstants.HAS_NO_DEBIT_CARD_ID_MSG);
        }
    }

    public boolean hasCouponId() {
        return StringUtils.isNotEmpty(this.couponId) && !CommonConstants.NO_USE_COUPON.equals(this.couponId);
    }

    public boolean isReRouteOrSplitOrder(){
        return StringUtils.isNotEmpty(this.bankInfoToken);
    }

    public boolean isPreLoan() {
        return LendTypeEnum.isHeavyPreLoan(this.lendType);
    }

    public boolean isLightPreLoan() {
        return LendTypeEnum.isLightPreLoan(this.lendType);
    }

}
