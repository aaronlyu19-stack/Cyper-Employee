package cn.caijiajia.payment.service.common.callback.paygw;

import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackResponse;

/**
 * paygw回调
 *
 * @date 2021-09-28 14:38
 */
public interface IPayGwCallBackClient {

    /**
     * paygw 回调
     *
     * @param payGwCallBackRequest
     * @return
     */
    PayGwCallBackResponse payGwCallBack(PayGwCallBackRequest payGwCallBackRequest);

}
