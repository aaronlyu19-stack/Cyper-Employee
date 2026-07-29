package cn.caijiajia.payment.service.paychannel.allinpay.delegator;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.*;

/**
 * @author liMingLiang
 * @date 2019-12-03
 */
public interface IAllInChinaPayCreditRepayClient {

    /**
     * 注册
     */
    AllInChinaPayCreditCardRepayMemberRegisterResp memberRegister(AllInChinaPayCreditCardRepayMemberRegisterReq req);

    /**
     * 开通借记卡
     */
    AllInChinaPayCreditCardRepayBindDebitCardSubmitResp bindDebitCardSubmit(AllInChinaPayCreditCardRepayBindDebitCardSubmitReq req);


    /**
     * 开通借记卡结果查询
     */
    AllInChinaPayCreditCardRepayBindDebitCardResultResp bindDebitCardResult(AllInChinaPayCreditCardRepayBindDebitCardResultReq req);


    /**
     * 信用卡还款
     */
    AllInChinaPayCreditCardRepaySubmitResp creditCardRepaySubmit(AllInChinaPayCreditCardRepaySubmitReq req);


    /**
     * 信用卡还款结果查询
     */
    AllInChinaPayCreditCardRepayResultResp creditCardRepayResult(AllInChinaPayCreditCardRepayResultReq req);


}
