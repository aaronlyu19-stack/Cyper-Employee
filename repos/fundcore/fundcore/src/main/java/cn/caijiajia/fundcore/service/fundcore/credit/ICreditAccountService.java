package cn.caijiajia.fundcore.service.fundcore.credit;


import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;

public interface ICreditAccountService {

    /**
     * 发起授信申请
     * @param applyCreditReq
     * @return
     */
    ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq);

    /**
     * 获取用户的额度信息
     * @param req
     * @return
     */
    CreditAccountResp getCreditAccountInfo(CreditAccountReq req);

    /**
     * 获取用户的账户信息
     * @param req
     * @return
     */
    CreditAccountRespExtend getCreditAccountInfoCommon(CreditAccountReq req);
    /**
     * 查询用户的授信信息
     * @param creditInfoDto
     * @return
     */
    CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto);
}
