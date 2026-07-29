package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.tckj.entity.vo.TckjRepayPlan;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepayPlanNotify extends RestFulRequestBody {
    private static final long serialVersionUID = -5415530966405465263L;
    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private Long orderId;

    /**
     * 剩余应还总金额
     * 位：分；显示最新的应还款额
     */
    private Integer totalAmount = 0;

    /**
     * 剩余应还总本金
     * 单位：分；显示最新的应还本金
     */
    private Integer totalPrincipal = 0;

    /**
     * 剩余应还总利息
     *单位：分；显示最新的应还利息
     */
    private Integer totalInterest = 0;

    /**
     * 剩余应还总服务费用
     * 单位：分；显示最新的应还服务费
     */
    private Integer totalServiceFee = 0;

    /**
     * 服务费对客展示名称
     * 剩余应还总服务费用对客展示名称，默认服务费
     */
    private String totalServiceFeeName;

    /**
     * 剩余应还总服务费用明细
     * 单位：分。{"平台服务费":123,"贷款服务费":323}。
     * 所有金额的和=totalServiceFee（总服务费）。
     * 各机构根据自己的费用情况填写
     */
    private JSON totalServiceFeeDetail;


    /**
     * 是否支持提前结清
     * 0：支持，1：不支持
     */
    private Integer canAdvance = 0;

    /**
     * 提前还款违约金
     */
    private Integer penalty = 0;

    /**
     * 总逾期费
     * 逾期费；显示最新的金额
     */
    private Integer totalOverdue = 0;

    /**
     * 总逾期费对客展示名称
     * 总逾期费对客展示名称，默认逾期费
     */
    private String totalOverdueFeeName;

    /**
     * 总逾期费明细
     * 单位：分。{"罚息":123,"担保违约金":323}。
     * 所有金额的和=totalOverdue（总逾期费）。
     * 各机构根据自己的费用情况填写
     */
    private JSONObject totalOverdueFeeDetail;

    /**
     * 优惠券减免费用
     * 单位 分。优惠券整体减免的金额
     */
    private Integer totalDiscountFee;

    /**
     * 还款银行名称
     * 银行中文名称，前端展示使用
     */
    private String bankName;

    /**
     * 还款银行卡号
     */
    private String bankCard;

    /**
     * 还款计划列表
     */
    private List<TckjRepayPlan> repayPlanList;

    /**
     * 描述信息
     * 页面对客展示描述，可展示
     * 例如 披露多方放款比例、提示用户还款计费逻辑等信息
     */
    private String description;
}
