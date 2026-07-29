package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.CreditStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryCreditResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.CreditNotifyTaskExecutor;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class YqgCreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Autowired
    private YqgCreditService yqgCreditService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private YqgNotifyService yqgNotifyService;
    @Autowired
    private CreditNotifyTaskExecutor creditNotifyTaskExecutor;

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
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
        final String appId = channelConfig.getChannelBaseConfig().getAppId();
        creditNotifyTaskExecutor.asyncNotify(() -> {
            // 通知第三方授信结果
            final QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), channel);
            final YqgQueryCreditResponse yqgQueryCreditResponse = yqgCreditService.queryCredit(userApply.getSerial(), queryCreditResponse);
            yqgNotifyService.notify(egressAlias, creditResultNotify, appId, JSON.toJSONString(yqgQueryCreditResponse));
            if (CreditStatus.ALLOW.getCode().equals(yqgQueryCreditResponse.getStatus())) {
                // 通知第三方额度信息
                final YqgQueryLimitResponse yqgQueryLimitResponse = yqgCreditService.queryLimit(userApply.getSerial(), queryCreditResponse);
                final String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
                yqgNotifyService.notify(egressAlias, availableQuotaChangeNotify, appId, JSON.toJSONString(yqgQueryLimitResponse));
            }
        });
    }

}
