package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;



/**
 * <pre>
 * 重资产账户有效期过期回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/19
 */
@Slf4j
@Service
public class YqgAccountExpireNotifyServiceImpl implements IAccountExpireNotifyService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private YqgNotifyService yqgNotifyService;
    @Resource
    private YqgCreditService yqgCreditService;

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("YQG重资产账户有效期消息:{}", JSON.toJSON(request));

        boolean accountExpireNotNotify = configsUtil.commonInGray(CommonGraySwitch.ACCOUNT_EXPIRE_NOT_NOTIFY, channel(), request.getUid());
        if(BooleanUtils.isTrue(accountExpireNotNotify)){
            log.info("YQG重资产账户有效期消息，忽略处理:{}", JSON.toJSON(request));
            return;
        }

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("yqg AccountExpire user illegal");
            return;
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), channel());
        final Date expiryTime = queryCreditResponse.getExpiryTime();
        String notifyType = null;
        if (expiryTime != null && expiryTime.before(new Date())) {
            notifyType = "INVALID";
        }
        if (StringUtils.isBlank(notifyType)) {
            log.info("ygq AccountExpireNotify ignore");
            return;
        }

        //调额通知第三方
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel());
        final String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        final String appId = channelConfig.getChannelBaseConfig().getAppId();
        final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        final YqgQueryLimitResponse yqgQueryLimitResponse = yqgCreditService.queryLimit(userApply.getSerial(), null);
        yqgNotifyService.notify(egressAlias, availableQuotaChangeNotify, appId, JSON.toJSONString(yqgQueryLimitResponse));
    }

}
