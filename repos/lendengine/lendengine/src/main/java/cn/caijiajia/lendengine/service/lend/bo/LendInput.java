package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 12:27
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendInput {

    /**
     * 用户编号
     */
    private String uid;
    /**
     * 业务唯一序列号
     */
    private String bizSerial;
    /**
     * 借款卡
     */
    private String lendCardId;
    /**
     * 借款本金
     */
    private Integer lendAmount;
    /**
     * 分期
     */
    private Integer stage;
    /**
     * 优惠券编号
     */
    private String couponId;
    /**
     * 优惠券类型
     */
    private String couponType;
    /**
     * 还款卡
     */
    private String repayCardId;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 账户类型（轻资产/重资产）
     * 无用
     */
    private String lendAccountType;

    /**
     * 放款方产品编号
     */
    private String assetProductId;
    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 动码
     */
    private String vcode;
    /**
     * 动码序列号
     */
    private String vcodeSeqNo;

    /**
     * true跳过是验证vCode
     */
    private boolean skipVcode;


    /**
     * 无用
     */
    private String osType;
    /**
     * 无用
     */
    private String cjjId;
    /**
     * 无用
     */
    private String sessionId;

    /**
     * 轻资产为TRAFFIC_TRANSFER、TT_CASH
     */
    private String accountType;

    private String product;

    private String merchantNo;

    /**
     * TT账户通过raiseCredit授信之后，drools决定的最终放款账户类型
     * 无用
     */
    private String finalLendAccountType;

    /**
     * 一键贷，无用
     */
    private String channels;

    private Integer productId;
    private Integer groupId;
    /**
     * 一键贷，无用
     */
    private Integer withdrawFee;

    //大字段内容
    private Map<String, Object> extField;

    //业务类型标签
    private String bizTypeTag;

    private String orderType;

    /**
     * 无用
     */
    private boolean isFocusFlow;

    /**
     * 是否新借款流程
     */
    private boolean newRouteFlag;

    private String requestSource;

    private String routeVersion;


    /****************************************************以下数据提前计算*****************/

    private String lendSource;
    private BizTypeCode bizType;
    private UserInfo userInfo;
    /**
     * 该字段未看到实际用途，不建议赋值
     */
    @Deprecated
    private List<OrdersInfo> stageOrders;
    private Account account;
    private CardBo lendCard;
    private CardBo repayCard;
    private CustomerResp customer;
    private Coupon coupon;
    private Boolean isFirstLend;
    private Integer totalLimit;
    private StageOrderResp stageOrder;
    private PayBo payBo;
    private Integer availableLimit;
    /**
     * 申请金额
     */
    private Integer applyPrincipal;
    /**
     * 减免金额
     */
    private Integer reducePrincipal;

    private String productCd;

    private LendTypeCode lendType;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;

    /**
     * 资方放款模式(断直连tag)
     */
    private String fundLendMode;

    /**
     * 是否支持权益
     */
    private Boolean supportEquity;

    /**
     * 是否可以使用权益
     */
    private Boolean canUseEquity;

    /**
     * 是否已使用权益
     */
    private Boolean hasUsedEquity;

    /**
     * 权益产品编码
     */
    private String equityProductCd;

    /**
     * 权益token
     */
    private String equityToken;

    /**
     * 曝光的权益类型
     */
    private String exposeEquityProductClass;

    /**
     * 权益开通场景所在资源位
     */
    private String sceneType;

    /**
     * 借款所在地
     */
    private String lendLocationLabel;

    /**
     * 借款资金模式
     */
    private String loanFundMode;

    /**
     * 支持路由的资金列表（即「大列表」）assetId 列表（REQ-34839 息费明细改造），透传至放款轮询做白名单过滤。
     */
    private List<String> routableFundList;

}
