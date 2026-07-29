/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */

package cn.caijiajia.user.consumer;

import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.listhub.common.req.ListContentAddSingleReq;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.msg.UserClosedMsg;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserEventLog;
import cn.caijiajia.user.event.CloseEvent;
import cn.caijiajia.user.job.UserClosedListHistoryJob;
import cn.caijiajia.user.mapper.UserClosedListHistoryMapper;
import cn.caijiajia.user.mapper.UserEventLogMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.user.service.ChangeMobileService;
import cn.caijiajia.user.service.ThirdUserLoginService;
import cn.caijiajia.user.service.WeixinUserService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by jishuai on 17/6/15.
 * <p>
 * Description:
 */
@Component
@Slf4j
public class MsgQueueConsumer {

    @Autowired
    private WeixinUserService weixinUserService;

    @Autowired
    private UserEventsProducer userEventsProducer;

    @Autowired
    private ChangeMobileService changeMobileService;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private UserEventLogMapper userEventLogMapper;

    @Autowired
    private ListhubApiFeignClient listhubApiFeignClient;

    @Autowired
    private UserClosedListHistoryMapper userClosedListHistoryMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private UserRegistryDao userRegistryDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private ThirdUserLoginService thirdUserLoginService;

    @Autowired
    private SwitchConfig switchConfig;

    /**
     * 接收修改手机号消息
     */
    public void receiveChangeMobileMsg(@Payload Map<String, Object> messages) {
        log.info("user系统接收到修改手机号消息：{}", messages);
        if (Objects.equals(switchConfig.getReceiveChangeMobileMsg(), 1)) {
            changeMobile(messages);
        }else{
            log.info("已经进行了接口调用，忽略接收到的修改手机号消息");
        }
    }

    /**
     * 修改手机号
     * @param messages messages
     */
    public void changeMobile(Map<String, Object> messages) {
        log.info("开始修改手机号流程：{}", messages);
        ChangeMobileMsg userMsg = JSONObject.parseObject(JSON.toJSONString(messages), ChangeMobileMsg.class);
        String lockKey = String.format("CHANGE_MOBILE_LOCK:%s", userMsg.getUid());

        try {
            distributedLock.lock(lockKey);
            // 老手机号
            User user = userDao.findOneByMobileWithAllStatus(userMsg.getCurMobile());
            // 判断是否存在二次放号的用户。
            List<User> mobileInvalidUser = userDao.findALLByMobileLike(userMsg.getCurMobile()).stream().filter(u -> u.getStatus() == Meta.Status.MOBILE_INVALID).collect(Collectors.toList());
            // 存在二次放号的用户
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(mobileInvalidUser)) {
                List<User> userList = new ArrayList<>(mobileInvalidUser);
                if (user != null) {
                    userList.add(user);
                }

                List<User> collect = userList.stream().filter(u -> Objects.equals(u.getUid(), userMsg.getUid())).collect(Collectors.toList());
                if (collect.isEmpty()) {
                    user = null;
                }else{
                    user = collect.get(0);
                }
            }

            // 测试点
            if (user != null
                    && (user.getStatus() == null || user.getStatus() == Meta.Status.NO_PASSWORD || user.getStatus() == Meta.Status.NORMAL || user.getStatus() == Meta.Status.MOBILE_INVALID)) {
                try {
                    // 处理更改手机号数据
                    changeMobileService.handleChangeMobileUserData(user, userMsg.getNewMobile(), userMsg.getScene());
                    // 记录更改手机号事件日志
                    if (Objects.equals(configs.getUserEventLogSwitch(), 1)) {
                        // 生产不走这里。
                        UserEventLog userEventLog = new UserEventLog();
                        userEventLog.setUid(user.getUid());
                        userEventLog.setMobile(user.getMobile());
                        userEventLog.setEvent("CHANGE_MOBILE");
                        userEventLog.setEventInfo(JSON.toJSONString(messages));
                        userEventLog.setEventAt(new Date());
                        userEventLogMapper.saveUserEventLog(userEventLog);
                    }
                } catch (Exception e) {
                    log.error("[修改手机号异常]" + JSON.toJSONString(user), e);
                }
            } else {
                log.warn("修改手机号时，老用户不存在或状态异常：{}", user);
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 客户销户（新工单）
     *
     */
    public void customerCloseAccount(@Payload Map<String, Object> messages) {
        log.info("user系统接收到客户注销消息：{}", messages);
        if (messages != null) {
            // 如果不为该项目下的待审批事件，直接返回
            if (!"STATUS_APPROVED".equals(messages.get("status"))) {
                return;
            }
            handleCloseAccountMsg(messages);
        }
    }

    /**
     * 微信公众号绑定消息
     *
     * @param message
     */
    public void receiveWeixinFollowMsg(@Payload Map<String, Object> message) {
        log.info("user系统接收到微信公众号绑定消息：{}", message);
        WeixinFollowMsg weixinFollowMsg = JSONObject.parseObject(JSON.toJSONString(message), WeixinFollowMsg.class);
        if (!WeixinFollowMsg.validate(weixinFollowMsg)) {
            log.warn("微信公众号绑定消息不全：msg = " + JSON.toJSONString(weixinFollowMsg));
            return;
        }

        weixinUserService.follow(weixinFollowMsg.getAppId(), weixinFollowMsg.getOpenId(), weixinFollowMsg
                .getUnionId(), weixinFollowMsg.getNickname(), weixinFollowMsg.getUserInfo());
    }

    /**
     * 微信公众号解绑消息
     *
     * @param message
     */
    public void receiveWeixinUnfollowMsg(@Payload Map<String, Object> message) {
        log.info("user系统接收到微信公众号解绑消息：{}", message);
        WeixinUnfollowMsg weixinUnfollowMsg = JSONObject
                .parseObject(JSON.toJSONString(message), WeixinUnfollowMsg.class);
        if (!WeixinUnfollowMsg.validate(weixinUnfollowMsg)) {
            log.warn("微信公众号解绑消息不全：msg = " + JSON.toJSONString(weixinUnfollowMsg));
            return;
        }

        weixinUserService.unfollow(weixinUnfollowMsg.getAppId(), weixinUnfollowMsg.getOpenId());
    }

    /**
     * http://jira.caijj.net/browse/REQ2019-381
     * 新的用户注销流程，新工单还不确定是否还用，旧工单已删除
     *
     * （生产走这个）
     *
     */
    public void receiveCustomersystemCloseAccount(@Payload Map<String, Object> message) {
        log.info("user系统接新的用户注销流程消息：{}", message);
        if(!CollectionUtils.isEmpty(message)) {
            handleCloseAccountMsg(message);
        }
    }

    /**
     * 处理销户消息
     * @param messages
     */
    public void handleCloseAccountMsg(Map<String, Object> messages) {
        //      手机号、uid
        HashMap<String, String> mobileToUid = new HashMap<>();
        // uid，老状态
        Map<String, String> uidToStatus = new HashMap<>();
        List<CustomerInfo> customerInfoList = JSONArray.parseArray(JSON.toJSONString(messages.get("customerInfoList")), CustomerInfo.class);

        if (!CollectionUtils.isEmpty(customerInfoList)) {
            for (CustomerInfo customer : customerInfoList) {
                if (StringUtils.isNotBlank(customer.getPhoneNumber())) {
                    mobileToUid.put(customer.getPhoneNumber(), customer.getUid());
                }
            }
        }

        if(!CollectionUtils.isEmpty(mobileToUid)){
            Collection<String> uids = mobileToUid.values();

            // 记录老状态
            for (String uid : uids) {
                User oneByUid = userDao.findOneByUid(uid);
                if (oneByUid != null) {
                    uidToStatus.put(uid, oneByUid.getStatus() == null ? null : oneByUid.getStatus().name());
                }
            }

            log.info("需要销户对应的uid：{}", uids);
            // 注销真注册表
            userDao.closeAccountByUidsBatch(uids);
            // 注销UserRegistry
            userRegistryDao.closeUserByUids(uids);
            log.info("销户成功：{}", uids);

            // 将第三方账户的绑定关系解绑。
            thirdUserLoginService.miniAppAutoUnBindThirdPartyPlatformUser(new ArrayList<>(uids));
            log.info("解除第三方微信绑定成功：{}", uids);

        }

        // 发布注销事件，后面的这些代码全部可以迁移到监听这个事件。
        if(!CollectionUtils.isEmpty(mobileToUid)){
            mobileToUid.forEach((mobile, uid) -> {
                CloseEvent closeEvent = new CloseEvent(this);
                closeEvent.setUid(uid);
                closeEvent.setMobile(mobile);
                closeEvent.setCloseAt(new Date());
                closeEvent.setOldStatus(uidToStatus.get(uid));
                eventPublisher.publishEvent(closeEvent);
            });
        }


        // 发送销户消息
        if(!CollectionUtils.isEmpty(mobileToUid)) {
            userEventsProducer.closeAccount(mobileToUid);

//            if (Objects.equals(configs.getSendCloseEvent(), 1)) {
//                mobileToUid.forEach((mobile, uid) -> {
//                    userEventsProducer.closeAccount(uid, mobile);
//                });
//            }

            // 发出用户注销（关闭）事件通知网关。
            // 和上面的有点不一样，这个事件在删除用户、被修改手机号的场景也要发送。
//            mobileToUid.forEach((mobile, uid) -> {
//                userCloseEventService.sendUserCloseEvent(uid);
//            });

//            mobileToUid.forEach((mobile, uid) -> {
//                // 记录session失效原因为”注销“。
//                sessionExpireReasonService.userClose(uid);
//            });

            // 记录注销事件日志
//            if (Objects.equals(configs.getUserEventLogSwitch(), 1)){
//                mobileToUid.entrySet().forEach(e->{
//                    UserEventLog userEventLog = new UserEventLog();
//                    userEventLog.setUid(e.getValue());
//                    userEventLog.setMobile(e.getKey());
//                    userEventLog.setEvent("CLOSED");
//                    userEventLog.setEventInfo("{}");
//                    userEventLog.setEventAt(new Date());
//                    userEventLogMapper.saveUserEventLog(userEventLog);
//                });
//            }
        }

    }

    /**
     * 用户注销消息上传
     * @param payload
     */
    public void uploadUserClosedList(@Payload JSONArray payload) {
        log.info("收到uploadUserClosedList消息：{}", payload.toJSONString());
        List<UserClosedMsg> userClosedMsgs = payload.toJavaList(UserClosedMsg.class);
        if (CollectionUtils.isEmpty(userClosedMsgs)){
            return;
        }
        for (UserClosedMsg userClosedMsg : userClosedMsgs) {
            doUploadUserClosedList(userClosedMsg);
        }
    }

    /**
     * 用户注销消息上传
     * @param userClosedMsg
     */
    private void doUploadUserClosedList(UserClosedMsg userClosedMsg) {

        try {
            String configCode = configs.getUserClosedListConfigCode();
            if(StringUtils.isEmpty(configCode)){
                configCode = mockConfigCode();
            }
            ListContentAddSingleReq req = ListContentAddSingleReq.builder()
                    .configCode(configCode)
                    .source("user")
                    .uid(userClosedMsg.getUid())
                    .domain("手机号")
                    .content(userClosedMsg.getMobile())
                    .eventDate(ObjectUtils.defaultIfNull(userClosedMsg.getClosedTime(), new Date()))
                    .build();

            List<Object> resps = listhubApiFeignClient.batchAddContent(Lists.newArrayList(req));
            if (!CollectionUtils.isEmpty(resps)){
                log.info("上报用户注销名单成功：{}", req);
                updateUserClosedHistoryStatus(userClosedMsg, "SUCCESS");
            } else {
                ListContentBo listContentBo = listhubApiFeignClient.queryListContent(userClosedMsg.getUid(), configCode, userClosedMsg.getMobile());
                if (Objects.nonNull(listContentBo)){
                    log.info("上报用户注销名单失败，但查询已存在：{}", req);
                    updateUserClosedHistoryStatus(userClosedMsg, "SUCCESS");
                } else {
                    log.info("上报用户注销名单失败，且查询不存在：{}", req);
                    updateUserClosedHistoryStatus(userClosedMsg, "FAILED");
                }
            }
        } catch (Exception e) {
            log.error("上报用户注销名单失败:" + JSON.toJSONString(userClosedMsg), e);
            updateUserClosedHistoryStatus(userClosedMsg, "EXCEPTION");
        }
    }

    private void updateUserClosedHistoryStatus(UserClosedMsg userClosedMsg, String status) {
        if (Objects.equals(userClosedMsg.getSource(), UserClosedListHistoryJob.class.getSimpleName())){
            userClosedListHistoryMapper.updateUserClosedListHistoryStatus(userClosedMsg.getUid(), status);
        }
    }

    private String mockConfigCode() {
        if (EnvUtil.isLocal() || EnvUtil.isDev() || EnvUtil.isSit()){
            return "G202205241";
        }
        throw new CjjServerException(422, "缺失user_closed_list_config_code配置");
    }

}
