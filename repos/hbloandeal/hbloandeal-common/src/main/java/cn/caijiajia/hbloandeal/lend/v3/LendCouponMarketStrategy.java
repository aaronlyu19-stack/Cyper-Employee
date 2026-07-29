package cn.caijiajia.hbloandeal.lend.v3;


import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * LendCouponMarketStrategy
 *
 * @author: gyk
 * @date: 2021/11/02
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendCouponMarketStrategy {

    @ApiModelProperty("优惠券列表")
    private List<CouponInfoVo> couponInfoVos;

    @ApiModelProperty("借款期限")
    private Integer stage;

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资产")
    private String assetProductId;

    @ApiModelProperty("产品")
    private String productCd;

    @ApiModelProperty("还款计划")
    private List<RepayDetailBo.RepayPlanInfo> repayPlanInfoList;

    @ApiModelProperty("策略响应")
    private LendCouponSceneSparklingResponse couponSceneResponse;

    @ApiModelProperty("最大可借金额")
    private Integer maxAmount;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("场景")
    private String scene;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("还款方式")
    private String repayType;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    //------ 以下是借款营销1.0所需参数---------

    @ApiModelProperty("分期信息")
    private StageInfo stageInfo;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("用户是否勾选权益")
    private Boolean hasSelectedEquity;

}
