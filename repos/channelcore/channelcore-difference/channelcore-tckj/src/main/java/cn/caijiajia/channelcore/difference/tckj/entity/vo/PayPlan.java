package cn.caijiajia.channelcore.difference.tckj.entity.vo;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 16:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayPlan {
    /**
     * 当期应还总金额
     * 单位：分.包含逾期费，服务费等。
     */
    private Integer amount;

    /**
     * 当期应还本金
     * 单位：分；
     */
    private Integer principal;

    /**
     * 当期应还利息
     * 单位：分；
     */
    private Integer interest;

    /**
     * 当期应还服务费
     * 单位：分；
     */
    private Integer serviceFee;

    /**
     * 对客展示名称
     * 当期应还服务费对客展示名称，默认服务费
     */
    private String serviceFeeName;

    /**
     *  当期服务费明细
     *  单位：分。{"平台服务费":123,"贷款服务费":323}。
     *  所有金额的和=serviceFee（当期服务费）。各机构根据自己的费用情况填写
     */
    private JSON serviceFeeDetail;

    /**
     * 优惠减免费用
     * 单位：分。当期存在优惠券减免时，必填;
     */
    private Integer couponDiscountFee;

    /**
     *  应还款日
     *  单位：毫秒；长度：13。时间戳
     */
    private long repayDate;

    /**
     * 期数
     */
    private Integer periodNo;
}
