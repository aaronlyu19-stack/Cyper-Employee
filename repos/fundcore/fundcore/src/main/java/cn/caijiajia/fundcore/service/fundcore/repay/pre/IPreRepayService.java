package cn.caijiajia.fundcore.service.fundcore.repay.pre;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 预还款处理接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 10:35
 * @Version 1.0
 **/
public interface IPreRepayService {

    /**
     * 预还款处理
     *
     * @param req
     * @return
     */
    PreRepayResp preRepayHandle(PreRepayReq req);

    BankEnum getBank();
}
