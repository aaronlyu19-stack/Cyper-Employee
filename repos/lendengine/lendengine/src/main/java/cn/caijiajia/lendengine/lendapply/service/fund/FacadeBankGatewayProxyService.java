package cn.caijiajia.lendengine.lendapply.service.fund;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author limingliang
 */
@Service
public class FacadeBankGatewayProxyService {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq getAvailableStagesReq) {
        List<GetAvailableStagesResp> list = bankGatewayProxyService.getAvailableStages(getAvailableStagesReq);
        if (list == null) {
            return Lists.newArrayList();
        }
        return list;
    }
}
