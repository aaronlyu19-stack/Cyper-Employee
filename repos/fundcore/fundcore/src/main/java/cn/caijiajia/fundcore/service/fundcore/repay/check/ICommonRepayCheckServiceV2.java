package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.List;
import java.util.Map;

/**
 * Created by zhanghao on 2019/6/14.
 */
public interface ICommonRepayCheckServiceV2 {

    void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq);

    default int priorityOrder(){
        return 1;
    }
}
