package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;

import java.util.List;

public interface IAvailableStageService {
    List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq req);
}
