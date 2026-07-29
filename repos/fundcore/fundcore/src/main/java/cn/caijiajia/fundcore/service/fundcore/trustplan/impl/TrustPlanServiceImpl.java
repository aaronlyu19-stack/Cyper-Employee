package cn.caijiajia.fundcore.service.fundcore.trustplan.impl;

import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.service.fundcore.trustplan.TrustPlanService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 信托还款计划查询
 *
 * @Author wangjingyuan
 * @Date 2019-11-25 14:03
 * @Version 1.0
 **/
@Service
public class TrustPlanServiceImpl implements TrustPlanService {

    @Autowired
    private DefaultTrustPlanServiceImpl defaultTrustPlanService;
    @Autowired
    private List<TrustPlanService> trustPlanServices;

    /**
     * 查询具体的实现类
     *
     * @param assetid
     * @param queryTrustAccountRequest
     * @return
     */
    @Override
    public QueryTrustAccountResponse queryTrustPlan(String assetid, QueryTrustAccountRequest queryTrustAccountRequest) {
        String bank = queryTrustAccountRequest.getBank();
        TrustPlanService trustPlanService = ServiceSupportUtils.getAnalysisService(trustPlanServices, BankEnum.valueOf(bank), defaultTrustPlanService);
        return trustPlanService.queryTrustPlan(assetid, queryTrustAccountRequest);
    }
}
