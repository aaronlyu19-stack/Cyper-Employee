package cn.caijiajia.customercenter.migration.compareservice;

import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * personas 系统用户信息处理类
 *
 * @author 付晓飞
 * @date 2024/8/28 下午3:21
 */
@Component
@Slf4j
public class PersonasUserService {

    public static final String JXD = "jxd";
    public static String JXD_PREFIX = JXD + "-";
    public static final String CUSTOMER_NO = "customer_no";
    public static final String CUSTOMER_NO_PREFIX = "01";
    public static final String CLOSED_ACCOUNT_STATUS = "CLOSED";
    public static final String CHANGE_MOBILE = "CHANGE_MOBILE";
    public static final String USER_REGISTER = "personas_register";

    @Resource
    private UserMapper userMapper;

    public CustomerInfoRes queryCustomerInfo(UserApplyInfo data) {

        CustomerInfoRes res = null;

        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, data.getUid());
        List<User> list = userMapper.findAllByCondition(condition);
        if (!CollectionUtils.isEmpty(list)) {
            User user = list.get(0);
            res = new CustomerInfoRes();
            BeanUtils.copyProperties(user, res);
            return handleEmptyProp(res, data);
        }
        return null;

    }

    private CustomerInfoRes handleEmptyProp(CustomerInfoRes res, UserApplyInfo data) {
        // 如果注册后, name和idNo还没有,从user_apply_info查一下
        if (StringUtils.isEmpty(res.getName()) || StringUtils.isEmpty(res.getIdentificationNo())) {
            if (data != null) {
                String name = data.getName();
                String identificationNo = data.getIdentificationNo();
                if (StringUtils.isNotBlank(name) || StringUtils.isNotBlank(identificationNo)) {
                    res.setName(name);
                    res.setIdentificationNo(identificationNo);
                }
            }
        }
        if (StringUtils.equals(res.getStatus(), CHANGE_MOBILE)) {
            res.setStatus(null);
        }
        return res;
    }

}
