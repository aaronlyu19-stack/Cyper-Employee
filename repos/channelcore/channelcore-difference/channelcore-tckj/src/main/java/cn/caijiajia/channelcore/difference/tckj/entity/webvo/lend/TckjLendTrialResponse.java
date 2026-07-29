package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.tckj.entity.vo.FeeDetail;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.PayPlan;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 14:29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 5800827808273424256L;

    /**
     * 总还款额
     * 单位：分。无值，填写0
     */
    private Integer totalAmount;

    /**
     * 总本金
     * 单位：分。无值，填写0
     */
    private Integer totalPrincipal;

    /**
     * 总利息
     * 单位：分。无值，填写0
     */
    private Integer totalInterest;

    /**
     * 总服务费
     * 单位：分。每期服务费用总和。依据机构实际情况填写
     */
    private Integer totalServiceFee;

    /**
     * 总服务费对客展示名称
     * 对客展示名称，如未传递此参数，默认对客展示服务费
     */
    private String totalServiceFeeName;

    /**
     * 服务费明细
     * 服务费明细。单位 分。所有金额的和=totalServiceFee。
     * 例：{"平台服务费":123,"贷款服务费":323}。依据机构实际情况填写
     */
    private JSON totalServiceFeeDetail;

    /**
     * 优惠券减免费用
     * 单位 分。优惠券整体减免的金额
     */
    private Integer totalDiscountFee;

    /**
     * 实际到账金额
     * 单位：分
     */
    private Integer payAmount;

    /**
     * 是否需要借款用途
     * 0，不需要；1，需要；默认0
     */
    private Integer needLoanUsage;

    /**
     * 是否需要其他费用
     * 0，不需要；1，需要；默认0
     */
    private Integer needFee;

    /**
     * 其他费用
     * 当needFee=1时，必填。本费用是一次性收取。
     * 如无，可不填。详见下面样例
     */
    private List<FeeDetail> feeDetail;

    /**
     * 还款计划列表
     */
    private List<PayPlan> repayPlanList;

    /**
     * 利率名称
     * 日利率 或者 月利率
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.InterestRateEnum
     */
    private String interestRateName;

    /**
     * 利率值
     * 与上一字段成对出现；如：0.264%
     * 1、百分比格式
     * 2、需要和合同披露保持一致
     */
    private String interestRateValue;

    /**
     * 年利率名称
     * 贷款年利率 或 综合年化利率
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.InterestRateEnum
     */
    private String annualInterestRateName;

    /**
     * 年利率值
     * 35.00%
     * 1、百分比格式
     * 2、需要和合同披露保持一致
     */
    private String annualInterestRateValue;

    /**
     * 地域归属地
     */
    private List<String> bankAreas;
}
