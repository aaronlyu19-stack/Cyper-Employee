package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeChangeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 额度管制消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class RiskAccountBlockCodeChangeConsumer {

    /**
     * 新增管制码
     */
    public static final String BLOCKED_OPERATE_TYPE_ADD = "ADD";
    /**
     * 删除管制码
     */
    public static final String BLOCKED_OPERATE_TYPE_DELETE = "DELETE";


    @Autowired
    private UserService userService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;
    @Autowired
    private RiskAccountService riskAccountService;

    /**
     * 处理消息
     *
     * @param riskAccountBlockCodeChangeBO 管制码变更消息
     */
    public void receive(@Payload RiskAccountBlockCodeChangeBO riskAccountBlockCodeChangeBO) {
        try {
            final String operateType = riskAccountBlockCodeChangeBO.getOperateType();
            if (!BLOCKED_OPERATE_TYPE_ADD.equals(operateType) && !BLOCKED_OPERATE_TYPE_DELETE.equals(operateType)) {
                log.warn("未知的管制码变更操作类型:{}", operateType);
                return;
            }
            final String uid = riskAccountBlockCodeChangeBO.getUid();
            if (StringUtils.isBlank(uid)) {
                log.warn("用户id为空,忽略");
                return;
            }
            // 用户注销忽略
            final UserBO userInfo = userService.getUserInfoUidAndChannel(uid, riskAccountBlockCodeChangeBO.getChannel());
            if (userInfo == null || userService.isUserUnavailable(userInfo)) {
                log.warn("用户不存在或已注销,忽略");
                return;
            }
            // 检查是否api用户
            final List<UserMapping> userMappingList = userService.getListByUid(uid);
            if (CollectionUtils.isEmpty(userMappingList)) {
                log.warn("非api渠道用户,忽略");
                return;
            }
            for (UserMapping userMapping : userMappingList) {
                final RiskAccountLimitBO riskAccountLimitBO = riskAccountService.queryRiskAccountLimit(userMapping.getChannel(), uid);
                if (riskAccountLimitBO == null) {
                    log.warn("无额度账户,忽略");
                    continue;
                }
                final RiskAccountBlockCodeChangeBO blockCodeChangeBO = RiskAccountMapping.INSTANCE.copy(riskAccountBlockCodeChangeBO);
                blockCodeChangeBO.setChannel(userMapping.getChannel());
                blockCodeChangeBO.setCuid(userMapping.getCuid());
                blockCodeChangeBO.setBusinessType(riskAccountLimitBO.getBusinessType());
                // 管制码通知
                riskAccountOperationService.blockCodeChange(blockCodeChangeBO);
            }
        } catch (Exception e) {
            log.error("处理授信结果消息时发生异常", e);
        }
    }

}
