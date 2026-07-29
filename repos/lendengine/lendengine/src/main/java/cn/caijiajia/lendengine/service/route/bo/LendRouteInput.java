package cn.caijiajia.lendengine.service.route.bo;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/6/7 16:13
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendRouteInput {

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 客户信息
     */
    private UserInfo userInfo;

    /**
     * 借款卡
     */
    private CardBo lendCard;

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
     * 账户信息
     */
    private Account account;

    /**
     * 借款渠道
     */
    private String lendSource;

    /**
     * TT账户授信之后，drools决定的放款账户类型
     */
    private String lendAccountType;//没有

    /**
     * 优惠券类型
     */
    private String couponType;

    /**
     * 优惠券ID
     */
    private String couponId;

    private String cjjId;//没有

    /**
     * 当前资方
     */
    private String currentAssetBanks;

    /**
     * 上次轮询使用的资方，如果首次，则无值
     */
    private String lastPollAssetBank;
    /**
     * 上次轮询使用的资金包，如果首次，则无值
     */
    private String lastPollAssetProductId;//没有

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;
    /**
     * 还款卡
     */
    private String repayCardId;//没有

    private String bizTypeTag;//没有

    /**
     * 前台传入的loanLifeToken， 透传给路由
     */
    private String bizSerial;

    private String requestSource;
    /**
     * 借款申请时间
     */
    private Date applyTime;
}
