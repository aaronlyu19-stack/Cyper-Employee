package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import lombok.*;

import java.util.List;

/**
 * 借款路由参数
 *
 * @author gyk
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendRouteParam {

    private String lendType;

    private String uid;

    private List<String> specialBanks;

    private TrialSchemeV2Req req;

    private String className;

    private String cachedBizType;

    private Integer lendAmount;

    private String repaymentMethod;

    private Integer stage;

    private String cachedAssetBank;

    private String cachedAssetProductId;

    private String loanLifeToken;

    private String accountType;

    private List<CouponInfoVo> couponInfoVos;

    private String productCd;

    private Boolean lendV3Switch;

    private LendSchemeSceneEnum scene;

    private Boolean firstLendScheme;

    private Boolean amountOverSecondReRouteFlag;

    private Boolean limitLessGrayConfig;

    /**
     * 用户是否支持权益流程
     */
    private Boolean supportEquity;

    /**
     * 当前次试算是否使用权益
     */
    private Boolean hasUsedEquity;
}
