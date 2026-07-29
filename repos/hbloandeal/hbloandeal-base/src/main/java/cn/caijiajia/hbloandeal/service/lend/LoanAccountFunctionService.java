package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class LoanAccountFunctionService {

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    /**
     * 获取订单信息(可包括stagePlan)
     */
    public Map<String, Object> getOrders(String uid, List<String> businessType, String orderNo, String includePlan) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(businessType)) {
            businessType = Lists.newArrayList(cn.caijiajia.loanutil.enums.BusinessTypeEnum.BALANCE_TRANSFER.toString(), cn.caijiajia.loanutil.enums.BusinessTypeEnum.CASH.toString(), cn.caijiajia.loanutil.enums.BusinessTypeEnum.CREDIT_TRANSACTION.toString(), BusinessTypeEnum.HB_IMPREST.toString());
        }
        return loanFeignClient.getStageOrders(
                uid,
                orderNo,
                businessType,
                null,
                Boolean.valueOf(includePlan),
                null,
                null,
                null,
                null
        );
    }
}
