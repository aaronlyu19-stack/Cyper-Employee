package cn.caijiajia.channelcore.difference.tckj.entity.vo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:52
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjRepayPlan {
    /**
     * 还款状态
     * 0：可还款，（可点击还款）
     * 1：待还款（未到还款日，还款按钮置灰），
     * 2：逾期，（用户可点击还款）
     * 3：已结清
     * 4：逾期不可还（用户不能点击还款。当用户多期逾期时，用来限制按顺序还款）
     */
    private Integer status;

    /**
     * 当期（应还／实还）总金额
     * 单位：分.包含逾期费，服务费等。
     * 当本期结清时，显示的是实还的金额
     */
    private Integer amount;

    /**
     * 当期（应还／实还）本金
     * 单位：分；当本期结清时，显示的是实还的金额
     */
    private Integer principal;

    /**
     * 当期（应还／实还）利息
     * 单位：分；当本期结清时，显示的是实还的金额
     */
    private Integer interest;

    /**
     * 当期（应还／实还）服务费
     * 单位：分；当本期结清时，显示的是实还的金额
     */
    private Integer serviceFee;

    /**
     * 服务费对客展示名称
     * 服务费对客展示名称
     */
    private String serviceFeeName;

    /**
     *  当期服务费明细
     *  单位：分。{"平台服务费":123,"贷款服务费":323}。
     *  所有金额的和=serviceFee（当期服务费）。
     * 各机构根据自己的费用情况填写
     */
    private JSON serviceFeeDetail;

    /**
     * 当期优惠减免费用
     * 	单位：分；
     */
    private Integer discountFee;

    /**
     * 实际还款总金额
     * 当有还款时必传
     */
    private Integer paidAmount;

    /**
     * 逾期费
     */
    private Integer overdue;

    /**
     * 逾期费对客展示名称、
     * 逾期费对客展示名称，默认逾期费
     */
    private String overdueFeeName;

    /**
     * 逾期费明细
     * 单位：分。{"罚息":123,"担保违约金":323}。
     * 所有金额的和=overdue（逾期费）。
     * 各机构根据自己的费用情况填写
     */
    private JSONObject overdueFeeDetail;

    /**
     * 最后应还款日
     * 单位：毫秒；长度：13。时间戳。（超过这天，表示逾期）
     */
    private Long repayDate;

    /**
     * 期数
     */
    private Integer periodNo;

    /**
     * 还款备注
     */
    private String remark;

    /**
     * 还款成功时间
     * 单位：毫秒；长度：13。毫秒时间戳，需精确到时分秒
     */
    private Long finishTime;

    /**
     * 可以还款时间
     * 单位：毫秒；长度：13。毫秒时间戳
     */
    private Long canRepayTime;

    /**
     * 还款方式
     * 1:主动还款；2:批扣。当未还时可空，当已还时必填
     */
    private Integer payType;

}
