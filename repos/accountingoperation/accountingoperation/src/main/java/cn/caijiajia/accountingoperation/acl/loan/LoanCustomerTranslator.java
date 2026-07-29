package cn.caijiajia.accountingoperation.acl.loan;

import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author yinjiaqi
 * @Date 2018/11/9 上午10:59
 */
@Component
public class LoanCustomerTranslator {
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    public CustomerResp getCustomerByUid(String uid) {
//        CustomerResp customerResp = loanFeignDelegator.getCustomerByUid(uid);
        CustomerResp customerResp = loanCustomerFeignClientProxy.getCustomerByUid(uid);
        if (Objects.isNull(customerResp)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("【uid:%s 对应客户不存在】", uid));
        }
        return customerResp;
    }

}
