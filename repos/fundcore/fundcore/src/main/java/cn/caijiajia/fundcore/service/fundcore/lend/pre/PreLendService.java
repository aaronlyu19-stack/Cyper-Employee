package cn.caijiajia.fundcore.service.fundcore.lend.pre;

import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;

/**
 *
 * @author 胡彪
 * @date 2020-03-17
 */
public interface PreLendService {
    PreLendResp preLend(PreLendReq req);
}
