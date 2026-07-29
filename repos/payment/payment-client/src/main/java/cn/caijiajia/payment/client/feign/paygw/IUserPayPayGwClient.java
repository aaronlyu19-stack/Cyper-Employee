package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.*;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeRequest;

/**
 * 封装 user pay 和 paygw 代扣的交互
 *
 * @date 2021-09-17 20:38
 */
public interface IUserPayPayGwClient {

    /**
     * 预代扣
     *
     * @param preUserPayGateWayRequest
     * @return
     */
    PreUserPayPayGwResponse preUserPay(PreUserPayPayGwRequest preUserPayGateWayRequest);

    /**
     * 代扣申请
     *
     * @param userPayApplyRequest
     * @return
     */
    UserPayPayGwResponse userPay(UserPayPayGwRequest userPayApplyRequest);

    /**
     * 代扣查询
     *
     * @param userPayQueryRequest
     * @return
     * 后续使用 userPayQueryV2
     */
    @Deprecated
    UserPayQueryPayGwResponse userPayQuery(UserPayQueryPayGwRequest userPayQueryRequest);

    /**
     * 代扣查询
     *
     * @param userPayResultQueryPayGwRequest
     * @return
     */
    UserPayResultQueryPayGwResponse userPayQueryV2(UserPayResultQueryPayGwRequest userPayResultQueryPayGwRequest);

    /**
     * 代扣关单接口
     * 调关单后，交易结果应以查询接口返回为准
     *
     * @param userPayCloseTradeRequest
     * @return
     */
    UserPayCloseTradeResponse userPayClose(UserPayCloseTradeRequest userPayCloseTradeRequest);

    /**
     * 分账
     *
     * @param userPayLedgerAccountPayGwRequest
     * @return
     */
    UserPayLedgerAccountPayGwResponse ledgerAccount(UserPayLedgerAccountPayGwRequest userPayLedgerAccountPayGwRequest);

    /**
     * 分账结果查询
     *
     * @param userPayLedgerAccountResultQueryPayGwRequest
     * @return
     */
    UserPayLedgerAccountResultQueryPayGwResponse ledgerAccountResultQuery(UserPayLedgerAccountResultQueryPayGwRequest userPayLedgerAccountResultQueryPayGwRequest);

}
