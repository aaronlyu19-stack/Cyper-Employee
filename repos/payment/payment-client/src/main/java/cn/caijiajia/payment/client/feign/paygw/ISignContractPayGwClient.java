package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwResponse;

public interface ISignContractPayGwClient {

    /**
     * 签约结果查询
     *
     * @param signContractResultQueryPayGwRequest
     * @return
     */
    SignContractResultQueryPayGwResponse resultQuery(SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest);

    /**
     * 根据四要素查询协议签约信息
     *
     * @param signContractSyncPayGwRequest
     * @return
     */
    SignContractFindPayGwResponse find(SignContractFindPayGwRequest signContractSyncPayGwRequest);

}
