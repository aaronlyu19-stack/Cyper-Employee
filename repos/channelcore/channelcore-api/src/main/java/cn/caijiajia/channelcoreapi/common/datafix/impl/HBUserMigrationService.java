package cn.caijiajia.channelcoreapi.common.datafix.impl;


import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcoreapi.common.datafix.BaseTxService;
import cn.caijiajia.channelcoreapi.common.datafix.IDataFixService;
import cn.caijiajia.channelcoreapi.common.datafix.bo.UserFixInfoBO;
import cn.caijiajia.channelcoreapi.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcoreapi.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.DataMigrateDetail;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


/**
 * 还享花存量开户删除
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Service
public class HBUserMigrationService implements IDataFixService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;

    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    @Autowired
    private DelegatorFactory delegatorFactory;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                log.info("start process,detail:{}", detail);
                String dynamicFields = detail.getDynamicFields();
                UserFixInfoBO userFixInfoBO = getFrom(dynamicFields);
                // 订单uid修复数据
                this.process(userFixInfoBO);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("stmt setup delete error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            }
        });
    }

    /**
     * 解析数据
     *
     * @param dynamicFields json数据
     * @return info
     */
    public UserFixInfoBO getFrom(String dynamicFields) {
        String info = JSON.parseObject(dynamicFields).getString("dynamicFields");
        UserFixInfoBO userFixInfoBO = new UserFixInfoBO();
        String[] split = info.split("&");
        userFixInfoBO.setName(split[0]);
        userFixInfoBO.setMobile(split[1]);
        userFixInfoBO.setUid(split[2]);
        userFixInfoBO.setOpenId(split[3]);
        userFixInfoBO.setIdNo(split[4]);
        userFixInfoBO.setChannel(Constants.HB_ROUTENAME);
        return userFixInfoBO;
    }

    private void process(UserFixInfoBO userFixInfoBO) {
        // 插入user表
        UserMapping userMapping = userRepository.findByChannelAndCuid(Constants.HB_ROUTENAME, userFixInfoBO.getOpenId());
        if (userMapping == null) {
            // 调用注册接口
            final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            UserBO userBO = registerUser(userFixInfoBO, userDelegator);
            ValidateUtil.checkArgument(userBO != null && StringUtils.isNotBlank(userBO.getUid()), ResponseEnum.USER_REGISTER_ERROR);
            userFixInfoBO.setUid(userBO.getUid());
            // 保存用户映射
            UserMapping newUser = converterUser(userFixInfoBO);
            userRepository.save(newUser);
        }
    }

    private UserBO registerUser(UserFixInfoBO userFixInfoBO, IUserDelegator userDelegator) {
        UserBO userBO = null;
        final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
        try {
            customerCenterDelegator.getCardInfoByCardNo(userFixInfoBO.getIdNo());
            //查询用户实名信息
            final CustomerMainBO customerMainBO = customerCenterDelegator.queryCustomerMainByIdNo(userFixInfoBO.getIdNo());
            final String realNameUid = Optional.ofNullable(customerMainBO).filter(CustomerMainBO::getRealname).map(CustomerMainBO::getUid).orElse(null);
            userBO = userDelegator.userRegistry(userFixInfoBO.getChannel(), userFixInfoBO.getMobile(), realNameUid);
        } catch (Exception e) {
            log.error("register user error,userFixInfoBO:{}", userFixInfoBO, e);
            String message = e.getMessage();
            if (StringUtils.isNotBlank(message) && message.contains("手机号和uid不匹配")) { 
                // 根据手机号查询用户信息
                UserBO userInfoByUid = userDelegator.getUserByUidAndChannel(userFixInfoBO.getUid(), userFixInfoBO.getChannel());
                if (userInfoByUid != null && !StringUtils.equals(userInfoByUid.getMobile(), userFixInfoBO.getMobile())) {
                    log.info("用户手机号变更，cuid[{}], uid[{}], 原手机号[{}], 新手机号[{}]", userFixInfoBO.getOpenId(), userInfoByUid.getUid(), userInfoByUid.getMobile(), userFixInfoBO.getMobile());
                    // 更新用户信息
                    userDelegator.changeMobile(userInfoByUid.getUid(), userFixInfoBO.getChannel(), userFixInfoBO.getMobile());
                    userBO = userDelegator.getUserByUidAndChannel(userFixInfoBO.getUid(), userFixInfoBO.getChannel());
                }
            } else {
                throw new RuntimeException(e);
            }
        }
        return userBO;
    }

    /**
     * 用户信息转换
     * @param userFixInfoBO 用户对象
     * @return 用户
     */
    public UserMapping converterUser(UserFixInfoBO userFixInfoBO) {
        UserMapping userInfo = new UserMapping();
        userInfo.setCuid(userFixInfoBO.getOpenId());
        userInfo.setUid(userFixInfoBO.getUid());
        userInfo.setChannel(userFixInfoBO.getChannel());
        userInfo.setName(userFixInfoBO.getName());
        userInfo.setMobile(userFixInfoBO.getMobile());
        return userInfo;
    }

}
