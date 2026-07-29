package cn.caijiajia.channelcoreapi.service.customer;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.customer.CustomerMainStatus;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 客户信息相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/14
 */
@Service("apiCustomerService")
public class CustomerService {

    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 极限贷JXD用户uid前缀
     */
    private static final String JXD_UID_PREFIX = "JXD";

    /**
     * 按Uid查询客户信息
     *
     * @param uid 用户Id
     * @return 客户信息
     */
    public CustomerMainBO queryMainInfo(String uid) {
        return delegatorFactory.getCustomerCenterDelegator().queryMainInfo(uid);
    }

    /**
     * 按身份证查询客户信息
     *
     * @param idNoList 身份证
     * @return 客户信息
     */
    public List<CustomerMainBO> queryCustomerMainByIdNos(List<String> idNoList) {
        return delegatorFactory.getCustomerCenterDelegator().queryCustomerMainByIdNos(idNoList);
    }

    /**
     * 身份证实名数据校验
     * 1. 如果有实名记录，过滤掉已注销和JXD数据
     * 2. 然后判断是否存在多条实名纪录
     * 3. 身份证有多条实名纪录，则抛出异常
     *
     * @param idCardCustomerMainBOList 身份证实名信息
     * @return 校验通过的身份证实名信息
     */
    public CustomerMainBO idCardRealNameCheck(List<CustomerMainBO> idCardCustomerMainBOList) {
        if (CollectionUtils.isEmpty(idCardCustomerMainBOList)) {
            return null;
        }

        List<CustomerMainBO> realNameCustomerList = idCardCustomerMainBOList.stream()
                .filter(Objects::nonNull)
                .filter(it -> !CustomerMainStatus.isInvalid(it.getStatus()))
                .filter(it -> !StringUtils.startsWithIgnoreCase(it.getUid(), JXD_UID_PREFIX))
                .filter(it -> Boolean.TRUE.equals(it.getRealname()))
                .collect(Collectors.toList());

        if (realNameCustomerList.size() > 1) {
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "身份证有多条实名记录拦截");
        }

        if (realNameCustomerList.isEmpty()) {
            return null;
        }

        return realNameCustomerList.get(0);
    }
}
