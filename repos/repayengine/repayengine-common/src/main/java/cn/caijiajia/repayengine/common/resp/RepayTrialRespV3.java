package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author lujie
 * @desc 还款试算接口响应报文，支持账期制和分期制,支持还款优惠券
 * @date 2019-08-19 18:28:05
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款试算结果")
public class RepayTrialRespV3 implements ILogExtend {

    @ApiModelProperty(value = "用户id", required = true)
    private String uid;

    @ApiModelProperty(value = "请求方流⽔号", required = true)
    private String bizSerial;

    @ApiModelProperty("订单总待还金额（V2.0.0接口与请求报文中的 repayAmount一致，V3.0.0接口由所有订单的应还总金额组成sum(OrderRepayTrial.orderLeftAmount))）")
    private Integer totalLeftAmount;

    @ApiModelProperty("本次试算后的实际应还总款金额，不大于请求参数的 repayAmount（注意与请求字段同名但是取值不同）" +
            "分期制：sum(OrderRepayTrial.orderRepayAmount)" +
            "账期制：不使用优惠券时用户的应还款总金额，使用优惠券时以实际摊分金额为准")
    private Integer repayAmount;

    @ApiModelProperty("本次试算后的优惠返现金额")
    private Integer rebateAmount;

    @ApiModelProperty("本次试算后的结清返现金额")
    private Integer refundAmount;

    @ApiModelProperty("应还订单详情")
    private List<OrderRepayTrial> orderRepayTrialList;

    @ApiModelProperty("支付方式组合（优惠券、溢缴款等）")
    private List<List<PaymentType>> paymentTypeList;

    @ApiModelProperty("优惠券信息：分期制有用，账期制无用")
    private List<CouponVerifyResp.CouponVerify> couponVerifyList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("paymentTypeListSize", CollectionUtils.isEmpty(paymentTypeList) ? 0 : paymentTypeList.size());
        map.put("orderRepayTrialListSize", CollectionUtils.isEmpty(orderRepayTrialList) ? 0 : orderRepayTrialList.size());
        return map;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("组合支付方式列表")
    public static class PaymentType {

        @ApiModelProperty(value = "支付类型名称（优惠券、溢缴款等）")
        private PayType payType;

        @ApiModelProperty(value = "支付类型总金额")
        private Integer paymentAmount;

        @ApiModelProperty("支付类型ID:如优惠券 ID，溢缴款账户号等")
        private String paymentId;
    }
}
