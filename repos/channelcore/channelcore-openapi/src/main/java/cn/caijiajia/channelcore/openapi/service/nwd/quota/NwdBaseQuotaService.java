package cn.caijiajia.channelcore.openapi.service.nwd.quota;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.AVAILABLE_QUOTA_CHANGE_NOTIFY;

/**
 * 你我贷用户额度变更service
 */
@Service
public class NwdBaseQuotaService {

    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ICreditQueryService creditQueryService;

    protected void quotaNotify(UserApply userApply,String limitStatus,Integer remainLimit) {
        // 查询用户的授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), userApply.getChannel());

        // 构建可用额度变更通知对象
        NwdAvailableQuotaChangeNotify notify = NwdAvailableQuotaChangeNotify.builder()
                .applyNo(queryCreditResponse.getApplyNo())
                .quotaStatus(limitStatus)
                .creditAmount(queryCreditResponse.getLimit())
                .remainAmount(queryCreditResponse.getMaxAmount())
                .build();
        if(remainLimit != null){
            notify.setRemainAmount(remainLimit);
        }


        // 根据用户申请的渠道，获取相应的通道配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(userApply.getChannel());
        // 从通道配置中获取可用额度变更通知的配置信息
        String availableQuotaChangeNotifyUrl = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        // 获取通道的基础配置中的别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 构建并发送通知消息
        configNotifyService.egressPost(SystemConstant.NWD_ROUTENAME, egressAlias, AVAILABLE_QUOTA_CHANGE_NOTIFY, availableQuotaChangeNotifyUrl,
                JSON.toJSONString(notify), Maps.newHashMap(), null, true);
    }
}
