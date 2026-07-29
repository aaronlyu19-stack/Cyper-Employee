package cn.caijiajia.channelcore.components.service.customer;


import cn.caijiajia.channelcore.components.domain.credit.UserCloseCheckInfoBo;
import cn.caijiajia.channelcore.components.service.credit.CreditSupplementMapper;
import cn.caijiajia.customercenter.base.req.customer.CustomerCloseActionReq;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import org.springframework.stereotype.Service;

/**
 * @author xiayu
 */
@Service
public class CustomerConverter {
    /**
     * 获取注销用户请求
     * @param uid uid
     * @return CustomerCloseActionReq
     */
    public CustomerCloseActionReq getCustomerCloseActionReq(String uid) {
        return CustomerCloseActionReq.builder().uid(uid).build();
    }

    /**
     * 获取注销用户请求
     * @param customerCloseCheckResult customerCloseCheckResult
     * @return UserCloseCheckInfoBo
     */
    public UserCloseCheckInfoBo mapUserCloseCheckInfoBo(CustomerCloseCheckResult customerCloseCheckResult) {
        return CustomerMapper.INSTANCE.mapUserCloseCheckInfoBo(customerCloseCheckResult);
    }
}
