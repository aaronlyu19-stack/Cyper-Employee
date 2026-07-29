package cn.caijiajia.fundcore.service.fundcore.setdefaultcard;

import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;

public interface ISetDefaultCardService {
    CardResp setDefaultCard(CardReq cardReq);
}
