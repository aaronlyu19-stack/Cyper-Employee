package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 根据couponId判断券是否可用
 *
 * @author sjh
 * @date 2021/10/20 3:49 PM
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "优惠券校验请求")
public class CouponAvailableReq {
    /**
     * 用户uid
     */
    @ApiModelProperty("用户uid")
    @NotNull(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("优惠券id")
    private String couponId;

    /**
     * dcp商城，闪付支付，代偿，现金分期，大额贷等等。。。。用于获取对应的处理类，不能为空
     */
    @ApiModelProperty("场景业务类型")
    @NotNull(message = "场景业务类型不能为空")
    private String businessType;

    @ApiModelProperty("交易金额")
    @NotNull(message = "交易金额不能为空")
    private Integer transAmount;

    @ApiModelProperty("交易期数")
    private Integer transStage;

    @ApiModelProperty("资金方")
    @NotNull(message = "资金方不能为空")
    private String assetBank;

    @ApiModelProperty("资金方产品")
    @NotNull(message = "资金方产品不能为空")
    private String assetProductId;

    @ApiModelProperty("本次借款可动支最大金额")
    private Integer maxAmount;

    @ApiModelProperty("产品productCd")
    private String productCd;

    @ApiModelProperty("优惠券列表")
    List<CouponInfoBo> ableCouponDomList;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty(value = "是否已使用权益")
    private Boolean hasUsedEquity;
}
