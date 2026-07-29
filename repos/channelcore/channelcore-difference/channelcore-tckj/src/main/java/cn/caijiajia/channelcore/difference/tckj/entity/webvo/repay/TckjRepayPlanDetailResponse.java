package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 14:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepayPlanDetailResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 5345721320697154062L;
    /**
     * 总还款金额
     * 单位：分。
     * 如果多期，传每期的总和
     */
    private Integer amount = 0;

    /**
     * 当期还款本金金额
     * 单位：分。
     * 如果是提前结清，当期是指当期之前的所有应还；如果没有当期，则为0。
     */
    private Integer principal= 0;

    /**
     * 当期还款利息金额
     *单位：分。
     * 如果是提前结清，当期是指当期之前的所有应还；如果没有当期，则为0。
     */
    private Integer interest= 0;

    /**
     * 当期还款逾期费
     * 单位：分。
     * 如果是提前结清，当期是指当期之前的所有应还；如果没有当期，则为0。
     */
    private Integer overdueFee= 0;

    /**
     * 对客展示名称
     * 还款逾期费对客展示名称，默认逾期费。
     */
    private String overdueFeeName;

    /**
     * 当期逾期费明细
     * 单位：分。{"罚息":123,"担保违约金":323}。
     * 所有金额的和=overdueFee（当期还款逾期费）。
     * 各机构根据自己的费用情况填写
     */
    private JSONObject overdueFeeDetail;

    /**
     * 当期还款服务费
     * 单位：分。
     * 如果是提前结清，当期是指当期之前的所有应还；如果没有当期，则为0。
     */
    private Integer serviceFee= 0;

    /**
     * 服务费对客展示名称
     * 服务费对客展示名称
     */
    private String serviceFeeName;

    /**
     *  当期服务费明细
     *  单位：分。{"平台服务费":123,"贷款服务费":323}。
     *  所有金额的和=serviceFee（当期还款服务费）。
     *  各机构根据自己的费用情况填写
     */
    private JSON serviceFeeDetail;

    /**
     * 提前结清本金
     * 单位：分；如果是提前结清，有值；否则没值
     */
    private Integer advancePrincipal = 0;

    /**
     * 提前结清违约金
     * 单位：分如果是提前结清，有值；否则没值
     */
    private Integer penalty = 0;

    /**
     * 还款备注信息
     * 还款备注信息
     */
    private String remark;

    /**
     * 当期优惠减免费用
     * 单位：分；
     */
    private Integer discountFee;

    /**
     * 描述信息
     * 页面对客展示描述，可展示例如 提示用户还款计费逻辑”
     */
    private String description;
}
