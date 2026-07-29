package cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants;

import cn.caijiajia.payment.service.common.egress.constants.KuaiQianEgressPath;
import cn.caijiajia.payment.service.common.egress.egresschannelapi.IEgressChannelApi;
import cn.caijiajia.payment.common.constant.PayGwAppId;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import lombok.Getter;

import java.util.function.UnaryOperator;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
public enum KqBizType implements IPayChannelGwApi, IEgressChannelApi {

    /**
     * KqBizType
     */
    CONTRACT_SIGN("协议支付签约动码发送",
        "indAuthContent",
        "kuaiqian.pay.contract_sign",
        KuaiQianEgressPath::contractSign
    ),

    CONTRACT_VERIFY("协议支付签约动码验证",
        "indAuthDynVerifyContent",
        "kuaiqian.pay.contract_verify",
        KuaiQianEgressPath::contractverify
    ),

    CONTRACT_USER_PAY("协议支付扣款",
        "TxnMsgContent",
        "kuaiqian.pay.contract_user_pay",
        KuaiQianEgressPath::contractUserPay
    ),

    CONTRACT_USER_PAY_RESULT("协议支付扣款结果查询",
        "TxnMsgContent",
        "kuaiqian.pay.contract_user_pay_result",
        KuaiQianEgressPath::contractUserPayResult
    ),

    USER_PAY("普通代扣",
        "TxnMsgContent",
        "kuaiqian.pay.user_pay",
        KuaiQianEgressPath::userPay
    ),

    USER_PAY_RESULT("普通代扣结果查询",
        "TxnMsgContent",
        "kuaiqian.pay.user_pay_result",
        KuaiQianEgressPath::userPayResult
    ),
    ;

    /**
     * 业务描述
     */
    @Getter
    private String apiDesc;

    /**
     * 响应数据节点名称，实践可知与请求数据节点名称相同
     */
    private String respDataElementName;

    /**
     * 资金网关接口Id
     */
    @Getter
    private String payGwApi;

    /**
     * egress路径获取器
     */
    private UnaryOperator<String> egressPath;

    KqBizType(String apiDesc, String respDataElementName, String payGwApi, UnaryOperator<String> egressPath) {
        this.apiDesc = apiDesc;
        this.respDataElementName = respDataElementName;
        this.payGwApi = payGwApi;
        this.egressPath = egressPath;
    }

    public String obtainRespDataElementName() {
        return respDataElementName;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.KUAI_QIAN_PAY;
    }

    @Override
    public String egressPath(String merchantId) {
        return egressPath.apply(merchantId);
    }
}
