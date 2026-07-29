package cn.caijiajia.customercenter.customer.consumer;

import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.ContactPermission;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.ContactPermissionRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerChannelService;
import cn.caijiajia.customercenter.customer.service.ICustomerContactService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 客户消费者处理类
 */
@Component
@Slf4j
public class CustomerConsumer {

    @Resource
    private ContactPermissionRepo contactPermissionRepo;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private ICustomerContactService customerContactService;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private CustomerProducer customerProducer;

    @Resource
    private ICustomerService customerService;

    @Resource
    private ICustomerChannelService customerChannelService;

    /**
     * 针对查询客户号码服务的权限审批消息
     *
     * @param message
     */
    public void receiveContactPermission(@Payload JSONObject message) {
        log.info("receiveContactPermission收到的回调信息：{}", message);
        String key = message.getString("orderNo");
        try {
            distributedLock.lock(key);
            String status = message.getString("status");
            if (StringUtils.equals(status, "STATUS_APPROVED")) {
                JSONObject dataMap = message.getJSONObject("dataMap");
                String authorizedSystem = dataMap.getString("AUTHORIZED_SYSTEM");
                String phoneType = dataMap.getString("PHONE_TYPE");
                String usageScene = dataMap.getString("USAGE_SCENE");
                String purpose = dataMap.getString("PURPOSE");
                String createdBy = message.getString("startUid");
                String[] phoneTypes = phoneType.split(",");
                contactPermissionRepo.updateValidByAuthorizedSystem(false, authorizedSystem);
                for (String type : phoneTypes) {
                    ContactPermission contactPermission = new ContactPermission();
                    contactPermission.setAuthorizedSystem(authorizedSystem);
                    contactPermission.setPhoneType(type);
                    contactPermission.setUsageScene(usageScene);
                    contactPermission.setPurpose(purpose);
                    contactPermission.setCreatedBy(createdBy);
                    contactPermission.setValid(true);
                    contactPermissionRepo.save(contactPermission);
                }
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 用户手机号变更成功消息
     *
     * @param message 手机号变更消息
     */
    public void receiveMobileChangeSuccess(@Payload Map<String, Object> message) {

        try {
            if (message == null) {
                LogUtil.warn("变更手机号消息异常，消息为空", "receiveMobileChangeSuccess");
                return;
            }
            Object newMobile = message.get("newMobile");
            Object uid = message.get("uid");
            Object eventTrackId = message.get("_EVENT_TRACK_ID");
            if (uid == null || newMobile == null) {
                LogUtil.warn("变更手机号消息异常，uid或手机号为空", "receiveMobileChangeSuccess", message);
                return;
            }
            ParameterThreadLocal.setUid(String.valueOf(uid));
            ParameterThreadLocal.setRequester("userauth");
            String bizSerial = eventTrackId == null ? UUID.randomUUID().toString() : String.valueOf(eventTrackId);
            // 手机号变更加锁执行
            LockUtil.createCustomerLock(() -> customerService.changeMobile(bizSerial, String.valueOf(newMobile), String.valueOf(uid)), String.valueOf(uid));
            // 发送手机号变更消息
            CustomerUpdateReq customerUpdateReq = CustomerUpdateReq.builder()
                    .uid(String.valueOf(uid))
                    .bizSerial(bizSerial)
                    .mobile(String.valueOf(newMobile))
                    .build();
            customerService.sendCustomerMsg(customerUpdateReq, null, CustomerEventType.CHANGE_MOBILE);
        } catch (Exception e) {
            LogUtil.error("变更手机号消息处理异常", "receiveMobileChangeSuccess", e, message);
            throw e;
        }

    }

    /**
     * 处理有效的用户支付宝账户信息，增量同步数据
     *
     * @param message 用户支付宝账户信息
     */
    public void receiveValidAccountMsg(@Payload JSONObject message) {
        log.info("receive valid account info:{}", JSON.toJSONString(message));
        if (Objects.isNull(message)) {
            return;
        }
        String uid = message.getString("uid");
        String account = message.getString("account");

        //更新客户支付宝账户信息，并生成变更记录change log
        customerChannelService.updateCustomerAlipayAccount(uid, account);
    }

}
