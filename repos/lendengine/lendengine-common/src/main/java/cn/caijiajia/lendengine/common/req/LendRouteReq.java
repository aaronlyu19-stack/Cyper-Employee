package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import lombok.Data;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
public class LendRouteReq {

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 金额
     */
    private Integer lendAmount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     *
     */
    private String product;

    /**
     * 借款渠道
     */
    private LendSourceCode lendSource;

    /**
     * TT账户授信之后，drools决定的放款账户类型
     */
    private String lendAccountType;


    /**
     * 优惠券类型
     */
    private String couponType;

    private String cjjId;

    /**
     * 当前资方
     */
    private String currentAssetBanks;

    private String userInfo;
    private String cardBo;
    private String account;
    private String repayCardId;//新增
}
