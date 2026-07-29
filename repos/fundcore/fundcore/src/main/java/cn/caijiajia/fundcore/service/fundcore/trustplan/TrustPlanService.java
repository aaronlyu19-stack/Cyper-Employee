package cn.caijiajia.fundcore.service.fundcore.trustplan;

import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;

public interface TrustPlanService {

    QueryTrustAccountResponse queryTrustPlan(String assetid, QueryTrustAccountRequest queryTrustAccountRequest);

}
