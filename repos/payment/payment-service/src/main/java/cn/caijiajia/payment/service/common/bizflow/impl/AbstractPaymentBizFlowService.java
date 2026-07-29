package cn.caijiajia.payment.service.common.bizflow.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.service.common.bizflow.IPaymentBizFlowService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import org.springframework.core.annotation.AnnotatedElementUtils;

/**
 * payment bizflow业务抽象类
 *
 * @date 2021-08-30 19:35
 */
public abstract class AbstractPaymentBizFlowService<PaymentContextT> extends BaseBizFlowProcess<PaymentContextT> implements IPaymentBizFlowService<PaymentContextT> {

    @Override
    protected ProcessResult doProcess(ProcessContext<PaymentContextT> processContext, PaymentContextT paymentContextT) {

        // 初始化流程参数
        initFacts(processContext);
        // 预处理
        prePaymentProcess(paymentContextT);

        //业务处理节点
        ProcessResult result = process(paymentContextT);

        // 后处理
        postPaymentProcess(paymentContextT);
        // 刷新非业务变量
        refreshFacts(processContext);

        return result;
    }

    /**
     * 获取 bizflow 在 spring 容器中对应的 bean 名称
     * （bizflow 需使用 @Service @Repository @Controller @Component 修饰注入到spring容器中，根据 mvc模式此 module 使用@Service 更合适）
     *
     * 参考：
     *  AnnotatedElementUtils.getMergedAnnotation解释：https://blog.csdn.net/weixin_39687359/article/details/110528381
     * @return
     */
    @Override
    public String getName() {
        PaymentProcess paymentProcess = AnnotatedElementUtils.getMergedAnnotation(this.getClass(), PaymentProcess.class);
        if (paymentProcess == null) {
            throw new IllegalArgumentException("process 名称错误");
        }

        return paymentProcess.value();
    }

    @Override
    public void prePaymentProcess(PaymentContextT paymentContextT) {

    }

    @Override
    public void postPaymentProcess(PaymentContextT paymentContextT) {

    }

}
