package cn.caijiajia.channelcore.components.integration.customer;


import cn.caijiajia.channelcore.components.domain.credit.CloseCheckItem;
import cn.caijiajia.channelcore.components.domain.credit.UserCloseCheckInfoBo;
import cn.caijiajia.channelcore.components.service.customer.CustomerConverter;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.customercenter.base.req.customer.CustomerCloseActionReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerOperationFeignClient;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 客户心代理类
 * @author xiayu
 */
@Service
@Slf4j
public class CustomerProxy {

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private CustomerConverter customerConverter;

    @Autowired
    private CustomerOperationFeignClient customerOperationFeignClient;


    /**
     * 注销用户
     * @param uid 用户uid
     */
    public void closeUser(String uid) {
        CustomerCloseActionReq closeActionReq = customerConverter.getCustomerCloseActionReq(uid);
        customerFeignClient.closeCustomerAction(closeActionReq);
    }

    /**
     * 注销用户
     *
     * @param uid 用户uid
     * @return UserCloseCheckInfoBo
     */
    public UserCloseCheckInfoBo checkCloseUser(String uid) {
        ResponseData<CustomerCloseCheckResult> customerCloseCheckResultResponseData = customerOperationFeignClient.checkCloseCustomer(uid);
        CustomerCloseCheckResult result = customerCloseCheckResultResponseData.getData();
        UserCloseCheckInfoBo userCloseCheckInfoBo = customerConverter.mapUserCloseCheckInfoBo(result);
        if (userCloseCheckInfoBo.getCheckResult() == Indicator.N) {
            String reasons = userCloseCheckInfoBo.getCloseCheckItems().stream()
                    .filter(e -> !BooleanUtils.isTrue(e.getStatus()))
                    .map(CloseCheckItem::getCheckType)
                    .collect(Collectors.joining(","));
            userCloseCheckInfoBo.setMsg("用户注销校验失败：" + reasons);
        }
        return userCloseCheckInfoBo;
    }

    /**
     * 查询用户信息
     *
     * @param uid 用户uid
     * @return CustomerMainDto
     */
    public CustomerMainDto queryMainInfo(String uid) {
        ResponseData<CustomerMainDto> customerMainDtoResponseData = customerFeignClient.queryMainInfo(uid);
        return customerMainDtoResponseData.getData();
    }


}
