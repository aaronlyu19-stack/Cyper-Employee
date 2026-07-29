package cn.caijiajia.repayengine.service.route.grayroute;

import cn.caijiajia.repayengine.service.configuration.Configs;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/21
 */
@Service
public class GrayRepayBizFlowRouteService {

    public Boolean repayUseBizFlow(Configs configs, String uid, String repayWay, String repayType, List<GrayRouteOrderInfo> orderInfos) {
        return GrayRoute.repayUseBizFlow(configs, uid, repayWay, repayType, orderInfos);
    }
}
