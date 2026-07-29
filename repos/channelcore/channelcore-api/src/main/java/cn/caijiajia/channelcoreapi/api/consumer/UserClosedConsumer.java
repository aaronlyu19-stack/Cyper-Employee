package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcoreapi.domain.user.UserClosedBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.user.UserOperationService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 用户注销消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class UserClosedConsumer {

    @Autowired
    private UserService userService;
    @Autowired
    private UserOperationService userOperationService;

    /**
     * 处理消息
     *
     * @param message 用户注销消息
     */
    public void receive(@Payload String message) {
        try {
            if (StringUtils.isBlank(message)) {
                log.info("接收用户注销消息为空，忽略处理！");
                return;
            }
            List<UserClosedBO> userClosedList = JSON.parseArray(message, UserClosedBO.class);
            if (CollectionUtils.isEmpty(userClosedList)) {
                log.info("接收用户注销消息为空-，忽略处理！");
                return;
            }
            List<UserClosedBO> userClosedNewList = Lists.newArrayList();
            for (UserClosedBO userClosedBO : userClosedList) {
                final String uid = userClosedBO.getUid();
                final Date closedTime = userClosedBO.getClosedTime();
                if (StringUtils.isBlank(uid) || closedTime == null) {
                    continue;
                }
                final List<UserMapping> userMappingList = userService.getListByUid(uid);
                if (CollectionUtils.isEmpty(userMappingList)) {
                    log.warn("非api渠道用户,忽略");
                    continue;
                }
                for (UserMapping userMapping : userMappingList) {
                    UserClosedBO userClosedNew = new UserClosedBO();
                    userClosedNew.setMobile(userClosedBO.getMobile());
                    userClosedNew.setClosedTime(userClosedBO.getClosedTime());
                    userClosedNew.setChannel(userMapping.getChannel());
                    userClosedNew.setCuid(userMapping.getCuid());
                    userClosedNew.setUid(userMapping.getUid());
                    userClosedNew.setBizSerial(RandomUtil.uuid());
                    userClosedNewList.add(userClosedNew);
                }
            }

            if (CollectionUtils.isEmpty(userClosedNewList)) {
                return;
            }

            // 用户注销通知
            userOperationService.closeAccount(userClosedNewList);
        } catch (Exception e) {
            log.error("处理用户注销消息时发生异常", e);
        }
    }

}
