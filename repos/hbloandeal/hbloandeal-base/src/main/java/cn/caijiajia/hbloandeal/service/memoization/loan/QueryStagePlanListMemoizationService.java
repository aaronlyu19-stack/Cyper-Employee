package cn.caijiajia.hbloandeal.service.memoization.loan;

import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.memoization.loan
 * @date:2020/11/16
 **/
@Service
public class QueryStagePlanListMemoizationService extends AbstractMemoizationService<QueryStagePlanListMemoizationService.Param, List<StagePlanResp>> {
    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Override
    protected List<StagePlanResp> calculation(Param param) {
        return loanStagePlanFeignClient.getPlanInfo(QueryPlanListReq.builder()
                .uid(param.getUid())
                .planNoList(param.getRepayList())
                .build());
    }

    @Setter
    @Getter
    @Builder
    @EqualsAndHashCode
    public static class Param {
        private String uid;
        private List<String> repayList;
    }
}
