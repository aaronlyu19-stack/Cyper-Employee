package cn.caijiajia.fundcore.service.fundcore.openacct;

import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;

/**
 * @author 胡彪
 * @date 2020-03-04
 */
public interface OpenAcctService {

    OpenAcctResp openAcct(OpenAcctReq openAcctReq);
}
