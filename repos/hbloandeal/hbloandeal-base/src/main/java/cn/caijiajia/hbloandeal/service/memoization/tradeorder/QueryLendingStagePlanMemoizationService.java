package cn.caijiajia.hbloandeal.service.memoization.tradeorder;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.memoization.tradeorder
 * @date:2020/11/13
 **/
@Service
public class QueryLendingStagePlanMemoizationService extends AbstractMemoizationService<String, List<StagePlanDom>> {

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Override
    protected List<StagePlanDom> calculation(String uid) {
        List<StagePlanDom> stagePlanDomList = tradeOrderFeignClient.queryStagePlan(StagePlanQueryReq.builder()
                .uid(uid)
                .fetchPendingPlan(true)
                .build());
        if(stagePlanDomList.stream().anyMatch(stagePlanDom -> BooleanUtils.isTrue(stagePlanDom.isDownGrading()))) {
            throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG);
        }
        return stagePlanDomList;
    }
}
