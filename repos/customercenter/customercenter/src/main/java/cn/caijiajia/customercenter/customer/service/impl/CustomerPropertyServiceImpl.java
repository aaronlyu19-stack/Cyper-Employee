package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.service.ICustomerPropertyService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户资产信息处理类
 *
 * @author 黄士民
 * @date 2024/5/18 10:12
 */
@Slf4j
@Service
public class CustomerPropertyServiceImpl implements ICustomerPropertyService {

    @Autowired
    private List<ICustomerPropertyInfoService> customerPropertyInfoServices;

    @Resource
    private DistributedLock distributedLock;

    private static final String PROPERTY_LOCK_KEY = "propertyLockKey:%s";

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public Boolean saveProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        // 执行保存逻辑，如一个保存失败，开启整体事物回滚
        String lockKey = String.format(PROPERTY_LOCK_KEY, customerPropertyInfoReq.getUid());
        try {
            distributedLock.lock(lockKey);
            customerPropertyInfoServices.forEach(propertyService -> propertyService.saveCustomerProperty(customerPropertyInfoReq));
            return true;
        } catch (Exception e) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.ERR_SAVE_CUSTOMER_PROPERTY.getCode(), e.getMessage(), "CustomerPropertyServiceImpl", customerPropertyInfoReq);
        } finally {
            distributedLock.unlock(lockKey);
        }
        return false;
    }

    @Override
    public CustomerPropertyDto queryProperty(String uid, String customerNo, String channel, List<PropertyEnum> propertyTypeList) {
        CustomerPropertyDto customerPropertyDto = new CustomerPropertyDto();

        if (propertyTypeList.isEmpty()) {
            // 查询的资产属性为空，则不处理，抛出异常提示
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_PROPERTY_NO_EXIST, "CustomerPropertyServiceImpl", uid);
        }

        // 根据资产类型，走不同的查询逻辑，最后汇总到一个dto中
        List<ICustomerPropertyInfoService> propertyInfoServices = customerPropertyInfoServices.stream()
                .filter(customerProperty -> propertyTypeList.contains(customerProperty.getProperty()))
                .collect(Collectors.toList());

        propertyInfoServices.forEach(propertyService ->
                propertyService.buildCustomerProperty(uid, customerNo, channel, customerPropertyDto));

        return customerPropertyDto;
    }
}
