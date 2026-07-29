package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.payment.IPaymentDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.IRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;
import cn.caijiajia.channelcoreapi.integration.vcode.IVCodeDelegator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 外部调用接口工厂类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
@Component
public class DelegatorFactory {

    @Value("${channel.system.org:HB}")
    private String systemOrg;
    @Autowired
    private List<? extends IDelegator> delegatorList;

    /**
     * 获取外部调用接口
     *
     * @param tClass 接口名
     * @param <T>    接口类型
     * @return 外部接口委托类
     */
    public <T extends IDelegator> T getDelegator(Class<T> tClass) {
        return delegatorList.stream()
                .filter(delegator -> delegator.org().name().equals(systemOrg) && tClass.isInstance(delegator))
                .findFirst()
                .map(tClass::cast)
                .orElseThrow(() -> new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), CallError.NOT_SUPPORT_DELEGATOR_ERROR.getMsg()));
    }

    /**
     * 获取合同委托类
     *
     * @return IContractDelegator
     */
    public IContractDelegator getContractDelegator() {
        return getDelegator(IContractDelegator.class);
    }

    /**
     * 获取VCODE服务
     *
     * @return IVCodeDelegator
     */
    public IVCodeDelegator getVCodeDelegator() {
        return getDelegator(IVCodeDelegator.class);
    }

    /**
     * 获取支付引擎服务
     *
     * @return IPaymentEngineDelegator
     */
    public IPaymentEngineDelegator getPaymentEngineDelegator() {
        return getDelegator(IPaymentEngineDelegator.class);
    }

    /**
     * 获取支付引擎服务
     *
     * @return IPaymentDelegator
     */
    public IPaymentDelegator getPaymentDelegator() {
        return getDelegator(IPaymentDelegator.class);
    }

    /**
     * 获取客户服务
     *
     * @return ICustomerCenterDelegator
     */
    public ICustomerCenterDelegator getCustomerCenterDelegator() {
        return getDelegator(ICustomerCenterDelegator.class);
    }

    /**
     * 获取还款校验服务
     *
     * @return IRepayFrontDelegator
     */
    public IRepayFrontDelegator getRepayFrontDelegator() {
        return getDelegator(IRepayFrontDelegator.class);
    }

    /**
     * 获取还款服务
     *
     * @return IRepayEngineDelegator
     */
    public IRepayEngineDelegator getRepayEngineDelegator() {
        return getDelegator(IRepayEngineDelegator.class);
    }

    /**
     * 获取额度账户服务
     *
     * @return IRiskAccountDelegator
     */
    public IRiskAccountDelegator getRiskAccountDelegator() {
        return getDelegator(IRiskAccountDelegator.class);
    }
}
