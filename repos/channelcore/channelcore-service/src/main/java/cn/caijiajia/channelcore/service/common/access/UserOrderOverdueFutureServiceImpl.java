package cn.caijiajia.channelcore.service.common.access;


import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Map;

@Service
public class UserOrderOverdueFutureServiceImpl extends AbsAccessFutureCall {

    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public String getTargeKey() {
        return AccessTargetBizFlowEnum.ACC_RULE_NOT_USER_ORDER_OVERDUE.getTargetKey();
    }

    @Override
    public Boolean when(Map<String, Object> fact) {
        return true;
    }

    @Override
    public String then(Map<String, Object> fact) {
        String userOrderOverdueTag = ACCESS_TARGE_TRUE;
        Object uidObj = fact.get(ACCESS_RUN_ARGUMENT_UID);
        if (null == uidObj) {
            logger.warn(">>>>警告.参数不合法 直接返回 false");
            return ACCESS_TARGE_DEFAULT;
        }
        //查询该用户是否存在未还清订单
        String uid=uidObj.toString();
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(uid, null, null, false);
        if (stageOrderInfoResp != null && !CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            for (OrdersInfo orderInfoResp : stageOrderInfoResp.getOrdersInfoList()) {
                if (orderInfoResp!=null && StageOrderStatus.EXCEED.name().equalsIgnoreCase(orderInfoResp.getLendStatus())) {
                    logger.info("此用户有逾期订单! uid:"+uid);
                    userOrderOverdueTag=ACCESS_TARGE_FALSE;
                    break;
                }
            }
        }
        return userOrderOverdueTag;
    }


}