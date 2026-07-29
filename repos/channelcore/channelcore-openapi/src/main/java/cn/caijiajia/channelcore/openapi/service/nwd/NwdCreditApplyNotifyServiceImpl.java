package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.CREDIT_RESULT_NOTIFY;

/**
 * <pre>
 * 你我贷授信回调服务
 * </pre>
 */
@Service("nwdCreditApplyNotifyServiceImpl")
public class NwdCreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        String channel = userApply.getChannel();
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final String creditResultNotify = channelConfig.getCreditConfig().getCreditResultNotify();
        final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 查询额度
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), channel);

        configNotifyService.egressPost(channel, egressAlias, CREDIT_RESULT_NOTIFY, creditResultNotify,
                JSON.toJSONString(queryCreditResponse), Maps.newHashMap(), null, true);
    }

}
