package cn.caijiajia.payment.service.paychannel.yqb;

import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignApplyReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignUpReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.*;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
public interface IYqbDelegator {
    /**
     * 账号注册
     */
    YqbSignUpResp accountSignUp(YqbSignUpReq req);

    /**
     * 协议支付预绑卡
     */
    YqbSignApplyResp preSignCard(YqbSignApplyReq req);

    /**
     * 协议支付验动码
     */
    YqbSignSmsResp resumeSignCard(YqbSignSmsReq req);

    /**
     * 还款提交
     */
    YqbRepaySubmitResp repaySubmit(YqbRepaySubmitReq req);

    /**
     * 还款交易结果查询
     */
    YqbRepayResultResp repayResult(String bizSerial);

    /**
     * 商户余额查询
     */
    YqbMerchantAmountResp systemMerchantAmount();
}
