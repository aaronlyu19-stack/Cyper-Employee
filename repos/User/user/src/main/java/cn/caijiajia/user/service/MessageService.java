/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;

import cn.caijiajia.singlemsgjob.feignclient.SinglemsgjobFeignClient;
import cn.caijiajia.singlemsgjob.req.PushReq;
import cn.caijiajia.singlemsgjob.req.UidsPushReq;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserPendingMessage;
import cn.caijiajia.user.form.PendingMessageForm;
import cn.caijiajia.user.form.PushMessageForm;
import cn.caijiajia.user.mapper.UserPendingMessageMapper;
import cn.caijiajia.user.utils.DataSourceUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * @author Elliott
 */
@Service
public class MessageService {

    private static Logger logger = LoggerFactory.getLogger(MessageService.class);

    private static final Integer BATCH_QUERY_SIZE = 5000;

    @Resource(name = "taskExecutor")
    private Executor taskExecutor;

    @Autowired
    private UserDao userDao;

    @Autowired
    private SinglemsgjobFeignClient singlemsgjobFeignClient;

    @Autowired
    private UserPendingMessageMapper userPendingMessageMapper;

    /**
     * 根据用户ID或者用户手机号码进行推送，如果是按手机号码推则只能推送给拿铁用户
     *
     * @param pushMessageForm
     */
    public void pushUserMessage(PushMessageForm pushMessageForm) {
        String uid = pushMessageForm.getUid();
        String mobile = pushMessageForm.getMobile();
        List<String> uids = pushMessageForm.getUids();
        List<String> mobiles = pushMessageForm.getMobiles();

        if ((uids != null && uids.size() > 0) || (mobiles != null && mobiles.size() > 0)) {
            taskExecutor.execute(new UidsMessagePushTask(pushMessageForm));
        } else {
            if (StringUtils.isEmpty(uid) && !StringUtils.isEmpty(mobile)) {
                User user = userDao.findOneByMobile(mobile);

                if (user != null) {
                    uid = user.getUid();
                }
            }

            if (!StringUtils.isEmpty(uid)) {
                singlemsgjobFeignClient.pushMessage(PushReq.builder().appName(pushMessageForm.getAppName())
                        .msgTitle(pushMessageForm.getMsgTitle())
                        .content(pushMessageForm.getContent()).itemMeta(pushMessageForm.getItemMeta()).uid(uid)
                        .type(pushMessageForm.getType())
                        .viewUrl(pushMessageForm.getViewUrl()).jumpUrl(pushMessageForm.getJumpUrl()).build());
            }
        }
    }

    public void savePendingMessage(PendingMessageForm pendingMessageForm) {

        UserPendingMessage userPendingMessage = new UserPendingMessage();
        userPendingMessage.setAppName(pendingMessageForm.getAppName());
        userPendingMessage.setUid(pendingMessageForm.getUid());
        userPendingMessage.setContent(pendingMessageForm.getContent());
        userPendingMessage.setMsgTitle(pendingMessageForm.getMsgTitle());
        userPendingMessage.setType(pendingMessageForm.getType());
        userPendingMessage.setJumpUrl(pendingMessageForm.getJumpUrl());
        userPendingMessage.setViewUrl(pendingMessageForm.getViewUrl());
        userPendingMessage.setItemMeta(pendingMessageForm.getItemMeta());
        userPendingMessage.setCreatedAt(new Date());
        userPendingMessage.setCreatedBy("Peter");

        userPendingMessageMapper.save(userPendingMessage);
    }

    /**
     * 由其它系统在确保 uid 和 deviceToken 等关联后调用，处理代推送给用户的消息
     *
     * @param uid
     * @param appName
     */
    public void pushUserMessagesInQueue(String uid, String appName) {
        notifyUser(uid, appName);
    }

    private void notifyUser(String uid, String appName) {
        try {
            List<UserPendingMessage> pendings = userPendingMessageMapper.getUserPendingMessages(uid, appName);

            for (UserPendingMessage pending : pendings) {

                if (!StringUtils.isBlank(pending.getContent())) {
                    singlemsgjobFeignClient.pushMessage(PushReq.builder().appName(pending.getAppName())
                            .msgTitle(pending.getMsgTitle())
                            .content(pending.getContent()).itemMeta(pending.getItemMeta()).uid(uid)
                            .type(pending.getType())
                            .viewUrl(pending.getViewUrl()).jumpUrl(pending.getJumpUrl()).build());
                }
                userPendingMessageMapper.setNotified(pending);
            }
        } catch (Exception e) {
            logger.error("----Failed to push message to user. uid = " + uid);
        }
    }

    class UidsMessagePushTask implements Runnable {

        private PushMessageForm pushMessageForm;

        public UidsMessagePushTask(PushMessageForm pushMessageForm) {
            this.pushMessageForm = pushMessageForm;
        }

        @Override
        public void run() {
            try {
                DataSourceUtil.setDataSourceByAppName(pushMessageForm.getAppName(), true);

                List<String> uids = pushMessageForm.getUids();
                List<String> mobiles = pushMessageForm.getMobiles();

                if (uids == null && mobiles != null) {
                    uids = new ArrayList<>();
                    List<String> inMobiles = new ArrayList<>();
                    Integer processed = 0;
                    for (String mobile : mobiles) {
                        inMobiles.add(mobile);
                        processed++;

                        if (inMobiles.size() == BATCH_QUERY_SIZE || processed == mobiles.size()) {
                            List<String> inUids = userDao.findUidsByMobiles(inMobiles);
                            if (inUids != null) {
                                uids.addAll(inUids);
                            }
                            inMobiles.clear();
                        }
                    }
                }

                if (uids != null && uids.size() > 0) {
                    DataSourceUtil.setDataSourceByUserId(uids.get(0));

                    UidsPushReq pushMessage = UidsPushReq.builder().build();
                    BeanUtils.copyProperties(pushMessageForm, pushMessage);
                    pushMessage.setUids(uids);
                    singlemsgjobFeignClient.pushUidsMessage(pushMessage);
                }
            } catch (Exception e) {
                logger.warn("Failed to push message", e);
            }
        }
    }

}
