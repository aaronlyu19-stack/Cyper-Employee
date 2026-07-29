package cn.caijiajia.payment.service.paychannel.yqb.client;

import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.CapsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.CapsResp;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSignReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSmsReq;

/**
 * @author liMingLiang
 * @date 2019/9/23
 */
public interface IYqbHttpClient {

    /**
     * 账号注册
     */
    CapsResp accountSignUp(CapsReq req);

    /**
     * 已绑卡信息查询
     */
    CapsResp bankCardInfoByAccount(CapsReq req);

    /**
     * 协议支付预绑卡
     */
    String preSignCard(IapsSignReq req);

    /**
     * 协议支付验动码
     */
    String resumeSignCard(IapsSmsReq req);

    /**
     * 还款提交
     */
    CapsResp repaySubmit(CapsReq req);

    /**
     * 还款交易结果查询
     */
    CapsResp repayResult(CapsReq req);

    /**
     * 系统垫资余额查询
     */
    CapsResp systemRepayBalance(CapsReq req);

    /**
     * 商户余额查询
     */
    CapsResp systemMerchantAmount(CapsReq req);
}
