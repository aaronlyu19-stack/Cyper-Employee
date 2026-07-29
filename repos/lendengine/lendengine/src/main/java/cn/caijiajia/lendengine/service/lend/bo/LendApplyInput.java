package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 15:04
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendApplyInput {

    /**
     * 用户编号
     */
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;
    /**
     * 产品编码,同产品工厂编码
     */
    private String productCd;
    /**
     * 借款卡
     */
    private String lendCardId;

    /**
     * 还款卡
     */
    private String repayCardId;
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
     * 放款方产品编号
     */
    private String assetProductId;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 轻资产、重资产
     */
    private UserAccTypeCode userAccTypeCode;

    /**
     * 借款渠道来源
     */
    private String lendSource;

    /**
     * 账户类型（轻资产/重资产）
     */
    private String lendAccountType;

    private String osType;
    private String cjjId;
    private String sessionId;


    //现金贷
    private Integer productId;
    private Integer groupId;

    //业务类型 经过真实账户类型反算出来的业务类型 ，其他业务系统支持的类型
    private String calcBizType;
    //真实账户类型 accountype
    private String accountType;

    private String bizTypeTag;

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;

    /**
     * 借款请求的唯一流水号，对应前台loanLifeToken
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

    private LendTypeCode lendType;

    /**
     * 借款降额灰度
     */
    private Boolean limitLessGrayFlag;

    /****************************************************以下数据提前计算*****************/

    private BizTypeCode bizType;
    private UserInfo userInfo;
    private List<OrdersInfo> stageOrders;
    private Account account;
    private CardBo repayCard;
    private CardBo lendCard;
    private CustomerResp customer;
    private Coupon coupon;
    private Boolean isFirstLend;
    private Integer totalLimit;
    private Integer availableLimit;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;
    //对客可用额度
    private Integer customerAvailableLimit;

}
