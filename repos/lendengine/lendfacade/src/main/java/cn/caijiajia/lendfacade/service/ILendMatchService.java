package cn.caijiajia.lendfacade.service;

import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.req.LendRouteRequest;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;

import java.util.List;

public interface ILendMatchService {

    /** 借款撮合
     * @param lendMatchRequest
     * @return
     */
    LendMatchResponse lendMatch(LendMatchRequest lendMatchRequest);

    /**
     * 获取放款路由
     * @param lendMatchRequest
     * @return LendRouteResponse
     */
    LendRouteResponse lendRoute(LendRouteRequest lendMatchRequest);

    /**
     * 保存撮合流水信息
     * @param lendMatchRequest
     * @param matchResponse
     */
    void saveMatchSerial(LendMatchRequest lendMatchRequest, LendMatchResponse matchResponse);

    /**
     * 查询执行项列表
     * @param bizSerial
     * @return
     */
    List<ExecutionItem> queryLendExecutionItem(String bizSerial);
}
