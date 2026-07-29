package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto;

import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limingliang
 */
@Data
public class BizDecisionCommonLendRouteReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;
    /**
     * 流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;
    /**
     * bizType
     */
    @NotBlank(message = "bizType 不能为空")
    private String bizType;
    /**
     * productCd
     */
    @NotBlank(message = "productCd 不能为空")
    private String productCd;
    /**
     * 金额
     */
    @NotNull(message = "lendAmount 不能为空")
    private Integer lendAmount;
    /**
     * 分期
     */
    @NotNull(message = "stage 不能为空")
    private Integer stage;
    /**
     * 优惠券Id
     */
    private String couponId;
    /**
     * 来源
     */
    @NotNull(message = "lendSource 不能为空")
   private String lendSource;
    /**
     * 调用来源
     */
    @NotNull(message = "lendRouteWay 不能为空")
    private LendRouteWayEnum lendRouteWay;

    /**
     * 真实年化费率
     */
    private String actualAnnualFeeRate;

    /**
     * 是否使用权益
     */
    private Boolean hasUsedEquity;
}
