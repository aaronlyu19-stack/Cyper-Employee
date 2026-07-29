package cn.caijiajia.payment.service.common.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

/**
 * payment业务流层接口
 *
 * @date 2021-08-30 18:48
 */
public interface IPaymentBizFlowService<PaymentContextT> {

    /**
     * 初始化非业务变量，流程判断变量
     *
     * @param processContext
     */
    void initFacts(ProcessContext<PaymentContextT> processContext);

    /**
     * 节点业务执行预处理
     *
     * @param paymentContextT
     */
    void prePaymentProcess(PaymentContextT paymentContextT);

    /**
     * 节点业务处理逻辑
     *
     * @param paymentContextT
     * @return
     */
    ProcessResult process(PaymentContextT paymentContextT);

    /**
     * 节点业务执行后处理
     *
     * @param paymentContextT
     */
    void postPaymentProcess(PaymentContextT paymentContextT);

    /**
     * 刷新非业务变量
     *
     * @param processContext
     */
    void refreshFacts(ProcessContext<PaymentContextT> processContext);
    
}
