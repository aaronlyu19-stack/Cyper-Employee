package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author xyq
 * @description CreditLimitResponse
 * @date 20220411
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreditLimitResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 38501538437810179L;


    /**合作方用户ID */
    private String userId;

    /**申请请求流水号 */
    private String applyNo;

    /**内部申请案件号 */
    private String lawId;

    /**授信额度 */
    private BigDecimal creditAmount;

    /**已使用额度 */
    private BigDecimal usedAmount;

    /**已冻结额度 */
    private BigDecimal frozenAmount;

    /**可用额度 */
    private BigDecimal availableAmount;

    /**起借金额 */
    private BigDecimal startLoanAmount;

    /**生效日期 YYYY-MM-DD*/
    private String effectiveDate;

    /**失效日期 YYYY-MM-DD*/
    private String expireDate;

    /** 账户过期时间 **/
    private Date accoExpireDate;
    /** 账户创建时间 **/
    private Date accoCreatedDate;

    /**状态
     *0-失败
     * 1-有效
     *
     * */
    private Integer status;

    /**最大可借期数 */
    private Integer maxLoanPeriods;

    /**支持的借款期数 */
    private List<Integer> supportPeriods;

    private List<FeeRateResp> feeRateInfoList;

    /**
     * 账户状态
     * */
    private String accountStatus;

    //用户id
    private String uid;

    /**
     * 是否注销
     */
    private String closed;

    /**
     * 是否被管制
     */
    private String blocked;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class FeeRateResp {

        private float interestRate;
        private float discountRate;
        //期数
        private Integer stage;
        private Integer productId;
        private float cooperateLateFeeRate;
        //年化定价
        private float annualFeeRate;
        private Integer groupId;
        private float cooperateFeeRate;
        private float lateFeeRate;
        //月手续费率
        private float feeRate;

    }

}
