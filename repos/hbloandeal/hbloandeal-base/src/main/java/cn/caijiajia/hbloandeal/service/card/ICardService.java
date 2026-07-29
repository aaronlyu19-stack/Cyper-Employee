package cn.caijiajia.hbloandeal.service.card;

import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.lend.resp.VcodeSendResp;
import cn.caijiajia.hbloandeal.lend.resp.VcodeVerifyResp;

public interface ICardService {
    VcodeSendResp signCardVCodeSend(VcodeSendReq VcodeSendReq);

    VcodeVerifyResp signCardVCodeVerify(VcodeVerifyReq VcodeVerifyReq);

    VcodeSendResp signCardVCodeSendV2(VcodeSendV2Req vcodeSendV2Req);

    VerifyVCodeResp paymentEngineCodeVerify(VCodeVerifyInput verifyReq);
}
