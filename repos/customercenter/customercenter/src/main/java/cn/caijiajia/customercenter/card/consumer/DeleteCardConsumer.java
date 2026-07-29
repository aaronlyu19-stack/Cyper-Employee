package cn.caijiajia.customercenter.card.consumer;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.customer.CustomerStatusReq;
import cn.caijiajia.customercenter.base.service.SwitchConfigService;
import cn.caijiajia.customercenter.base.service.TransactionWorker;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.card.service.CardChangeLogService;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 接收消息，删除用户卡相关信息
 *
 * @author 黄昊
 * @date 2024/5/6 3:56 PM
 */
@Component
@Slf4j
public class DeleteCardConsumer {

    @Resource
    private CardRepo cardRepo;

    @Resource
    private DataSourceTransactionManager transactionManager0;

    @Resource
    private CardChangeLogService cardChangeLogService;

    @Resource
    private CardService cardService;

    @Resource
    private CardConfigs configs;

    @Resource
    private ICustomerService customerService;

    @Resource
    private SwitchConfigService switchConfigService;

    private static final String UID = "uid";

    private static final String OPERATOR_UID = "operatorUid";

    /**
     * 接收客服系统消息，删除用户卡信息(个保法）
     * <p>
     * 个保法-处理删除用户敏感信息的消息。该操作不会删除实名认证的数据，只针对预绑定的卡信息进行删除。
     * </p>
     *
     * @param message 删除用户敏感信息的消息体，预期为包含用户UID和操作员UID的Map对象。
     */
    public void receiveDeleteCardMsg(@Payload Object message) {
        log.info("接收到receiveDeleteUserMsg消息：{}", message);
        // 临时开关，新客户中心暂不处理相关业务，后续删除开关
        if (0 == configs.getDealDeleteCardMsgSwitch() || Objects.isNull(message)) {
            log.error("receiveDeleteUserMsg is null");
            return;
        }
        try {
            Map<String, Object> result = JSON.parseObject(JSON.toJSONString(message));
            String uid = (String) result.get(UID);
            String operatorUid = (String) result.get(OPERATOR_UID);
            log.info("操作员：{},将用户删除：{}", operatorUid, uid);
            // 检查用户UID是否为空
            if (Objects.isNull(uid)) {
                log.error("接收消息内容错误:uid为空");
                return;
            }
            // 查询用户未实名的卡片信息
            List<Card> cardList = cardRepo.getUnRealNameCardsByUid(uid);
            if (CollectionUtils.isEmpty(cardList)) {
                return;
            }

            // 遍历卡片列表，逐个删除未实名卡片并记录删除操作
            cardList.forEach(card ->
                    new TransactionWorker() {
                        @Override
                        public void execute(Object t) {
                            cardChangeLogService.deleteUnRealNameCardInfo(operatorUid, card);
                        }
                    }.transactionThrowException(transactionManager0, null));
        } catch (Exception e) {
            log.error("receive delete card result message Thread error." + JSON.toJSONString(message), e);
            throw e;
        }
    }


    /**
     * 接受user系统用户注销消息，删除用户卡数据
     *
     * @param msg 用户注销信息
     */
    public void receiveUserCloseMsg(@Payload String msg) {
        log.info("customercenter接受用户注销消息：{}", msg);
        // 临时开关，新客户中心暂不处理相关业务，后续删除开关
        if (0 == configs.getReceiveUserCloseMsgSwitch()) {
            return;
        }
        try {
            List<UserCloseMsg> userCloseMsgs = JSON.parseArray(msg, UserCloseMsg.class);
            if (CollectionUtils.isEmpty(userCloseMsgs)) {
                return;
            }
            for (UserCloseMsg userCloseMsg : userCloseMsgs) {
                customerClose(userCloseMsg);
                cardService.dealUserCloseCardDelete(userCloseMsg);
            }
        } catch (Exception e) {
            log.error("用户注销失败,{}", msg, e);
            throw e;
        }
    }

    /**
     * 是否在客户中心注销灰度中
     *
     * @param userCloseMsg 用户注销信息
     */
    private boolean userInCustomerCloseGray(UserCloseMsg userCloseMsg) {
        if(Objects.nonNull(userCloseMsg)){
            return Boolean.TRUE.equals(switchConfigService.customerCloseSwitch(userCloseMsg.getUid()));
        }
        return false;
    }

    /**
     * 处理用户注销信息
     *
     * @param msg 用户注销信息
     */
    private void customerClose(UserCloseMsg msg) {
        try {
            SceneEnum sceneEnum = EnumUtils.getEnum(SceneEnum.class, msg.getScene(), SceneEnum.CUSTOMER_CLOSE_USER);
            String bizSerial = StringUtils.isNotBlank(msg.getBizSerial()) ? msg.getBizSerial() : UUID.randomUUID().toString();
            CustomerStatusReq req = CustomerStatusReq.builder()
                    .bizSerial(bizSerial)
                    .uid(msg.getUid())
                    .channel("HB")
                    .reason(msg.getReason())
                    .scene(sceneEnum)
                    .operator(msg.getOperator()).build();
            customerService.close(req);
        } catch (Exception e) {
            LogUtil.warn("用户注销失败", "customerClose", msg);
        }
    }

}
