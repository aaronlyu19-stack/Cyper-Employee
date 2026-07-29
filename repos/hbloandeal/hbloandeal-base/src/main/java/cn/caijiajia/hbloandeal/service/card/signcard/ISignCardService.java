package cn.caijiajia.hbloandeal.service.card.signcard;


import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.common.req.OutSideBindCardPageReq;
import cn.caijiajia.hbloandeal.common.req.ResignLocationInfoInsertReq;
import cn.caijiajia.hbloandeal.common.resp.OutSideBindCardPageResp;
import cn.caijiajia.loanproduct.common.Req.signcard.VerifyVCodeReq;

/**
 * @author liMingLiang
 * @date 2018/11/13
 * @description
 */
public interface ISignCardService {
    /**
     * 尝试进行协议支付绑卡操作，需要时会发送动码
     *
     * @param vCodeSendReq 发送动码入参
     * @return
     */
    VCodeSendOutput signCardVCodeSend(VCodeSendInput vCodeSendReq);

    /**
     * 动码校验，完成协议支付绑卡
     *
     * @param vCodeVerifyReq 验证动码入参
     */
    void signCardVCodeVerify(VCodeVerifyInput vCodeVerifyReq);


    /**
     * 信用飞接paymentengine校验动码
     *
     * @param vCodeVerifyReq 验证动码入参
     */
    void paymentEngineCodeVerify(VCodeVerifyInput vCodeVerifyReq);

    /**
     * 存重新签约居住地信息
     *
     * @param resignLocationInfoInsertReq
     */
    void insertResignLocationInfo(ResignLocationInfoInsertReq resignLocationInfoInsertReq);

    /**
     * 动码校验
     *
     * @param verifyVCodeReq
     */
    void verifyVcode(VerifyVCodeReq verifyVCodeReq);

    /**
     * 绑卡跳转第三方绑卡页信息获取
     *
     * @param outSideBindCardPageReq
     * @return
     */
    OutSideBindCardPageResp outSideBindCardPage(OutSideBindCardPageReq outSideBindCardPageReq);
}
