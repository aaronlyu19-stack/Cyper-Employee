package cn.caijiajia.fundcore.feign.loan;

import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * Created by huangshimin on 2019-06-28.
 */
@Component
public class LoanClient {

    @Lazy
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    /**
     * 放款成功后获取loan分期计划
     *
     * @param map
     * @return
     */
    public StageOrdersResp getLoanOrdersInfo(@RequestParam Map<String, String> map) {
        Boolean includePlan = map.get("includePlan") == null ? null : Boolean.valueOf(map.get("includePlan"));
        Boolean queryArchivedDat = map.get("includePlan") == null ? null : Boolean.valueOf(map.get("queryArchivedDat"));
        return loanFeignClientProxy.getOrdersInfo(map.get("uid"), Lists.emptyList(), Lists.newArrayList(map.get("orderNo")), Lists.emptyList(), includePlan, queryArchivedDat);
    }

    public TnqBillRespFeignV2 getLoanOrdersInfoV2(@RequestParam Map<String, String> map) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(map.get("uid"));
        tnqBillReqFeign.setBillNos(Lists.newArrayList(map.get("orderNo")));
        tnqBillReqFeign.setRange("T");
        return tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
    }
}
