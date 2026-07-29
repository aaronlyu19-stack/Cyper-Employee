package cn.caijiajia.repayfront.client;

import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LoanClient {

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private LoanFeignClient loanFeignClient;


    public List<OrdersInfo> getOrdersInfo(StageOrdersReq stageOrdersReq) {
        StageOrdersResp ordersResp = loanFeignClientProxy.getOrdersInfo(stageOrdersReq.getUid(), stageOrdersReq.getBusinessTypes(), stageOrdersReq.getOrderNo(), stageOrdersReq.getStatuses(), stageOrdersReq.getIncludePlan(), stageOrdersReq.getQueryArchivedData(), stageOrdersReq.getQueryAccount());
        if(ordersResp == null || CollectionUtils.isEmpty(ordersResp.getOrdersInfoList())){
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND,ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND.getMsg());
        }
        return ordersResp.getOrdersInfoList();
    }


    public String getLendItemValues(String uid,String itemKey){
        GetItemValueReq getItemValueReq = new GetItemValueReq();
        getItemValueReq.setUid(uid);
        getItemValueReq.setItemKeyList(Lists.newArrayList(itemKey));
        Map<String, Object> itemValueMap = loanFeignClient.getLendItemValues(getItemValueReq);
        if(MapUtils.isEmpty(itemValueMap) || itemValueMap.get(itemKey) == null){
            return null;
        }
        return (String) itemValueMap.get(itemKey);
    }
}
