package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserOperationEnum;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserClosedBO;
import cn.caijiajia.channelcoreapi.repository.UserOperationRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.repository.po.UserOperationRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 用户操作服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/11
 */
@Slf4j
@Service
public class UserOperationService {

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private UserOperationRecordRepository userOperationRecordRepository;
    @Autowired
    private UserRepository userRepository;

    /**
     * 用户注销
     *
     * @param userMapping 用户映射
     */
    public void closeAccount(UserMapping userMapping) {
        UserClosedBO userClosedBO = new UserClosedBO();
        userClosedBO.setMobile(userMapping.getMobile());
        userClosedBO.setChannel(userMapping.getChannel());
        userClosedBO.setCuid(userMapping.getCuid());
        userClosedBO.setUid(userMapping.getUid());
        userClosedBO.setBizSerial(RandomUtil.uuid());
        this.closeAccount(Lists.newArrayList(userClosedBO));
    }

    /**
     * 用户注销
     *
     * @param userClosedList 用户注销列表
     */
    public void closeAccount(List<UserClosedBO> userClosedList) {
        for (UserClosedBO userClosedBO : userClosedList) {
            final String channel = userClosedBO.getChannel();
            userRepository.closed(channel, userClosedBO.getUid());
            final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
            final String userClosedNotify = creditConfig.getUserClosedNotify();
            if (StringUtils.isBlank(userClosedNotify)) {
                log.warn("用户注销回调地址未配置,忽略");
                continue;
            }
            // 回调渠道
            notifyUserChange(UserOperationEnum.ACCOUNT_CLOSED, userClosedBO, channel, userClosedNotify);
        }
    }

    private void notifyUserChange(UserOperationEnum userOperationEnum, BaseNotifyBO notifyData, String channel, String notifyUrl) {
        try {
            // 获取进件流水号
            final String uid = notifyData.getUid();
            if (StringUtils.isBlank(notifyData.getChannelCreditSerial())) {
                final CreditApplyRecord acceptApplyRecord = creditQueryService.findAcceptApplyRecord(channel, uid);
                if (acceptApplyRecord != null) {
                    notifyData.setCuid(acceptApplyRecord.getCuid());
                    notifyData.setChannelCreditSerial(acceptApplyRecord.getRequestSerial());
                    //增加授信额度信息查询
                    CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(channel, uid, notifyData.getChannelCreditSerial());
                    notifyData.setCreditLimitBO(creditLimitBO);
                }
            }
            // 推送渠道
            final BaseChannelGwResult baseChannelGwResult = channelGwService.sendMsg(channel, notifyUrl, notifyData, BaseChannelGwResult.class);
            if (baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus())) {
                this.saveUserOperationRecord(userOperationEnum, notifyData, ResponseEnum.SUCCESS, ResponseEnum.SUCCESS.getMsg());
            } else {
                String message = Optional.ofNullable(baseChannelGwResult).map(BaseChannelGwResult::getRetMsg).orElse(ResponseEnum.NOTIFY_ERROR.getMsg());
                this.saveUserOperationRecord(userOperationEnum, notifyData, ResponseEnum.NOTIFY_ERROR, StringUtils.defaultIfBlank(message, ResponseEnum.NOTIFY_ERROR.getMsg()));
            }
        } catch (Exception e) {
            log.error("用户变更回调异常", e);
            this.saveUserOperationRecord(userOperationEnum, notifyData, ResponseEnum.NOTIFY_ERROR, StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.NOTIFY_ERROR.getMsg()));
        }
    }

    private void saveUserOperationRecord(UserOperationEnum userOperationEnum, BaseNotifyBO notifyData, ResponseEnum code, String message) {
        UserOperationRecord userOperationRecord = new UserOperationRecord();
        userOperationRecord.setOperationInfo(JSON.toJSONString(notifyData));
        userOperationRecord.setCode(code);
        userOperationRecord.setMessage(message);
        userOperationRecord.setChannel(notifyData.getChannel());
        userOperationRecord.setUid(notifyData.getUid());
        userOperationRecord.setBizSerial(notifyData.getBizSerial());
        userOperationRecord.setOperationType(userOperationEnum);
        userOperationRecordRepository.save(userOperationRecord);
    }
}
