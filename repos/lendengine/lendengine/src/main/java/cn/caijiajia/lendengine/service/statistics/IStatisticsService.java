package cn.caijiajia.lendengine.service.statistics;

import cn.caijiajia.lendengine.controller.request.CountMonitorReq;
import cn.caijiajia.lendengine.controller.response.CountMonitorResp;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-06 下午6:59
 */
public interface IStatisticsService {

    /**
     * 业务监控接口
     *
     * @Param: countMonitorReq
     * @return: CountMonitorResp
     */
    CountMonitorResp businessMonitor(CountMonitorReq countMonitorReq);

}
