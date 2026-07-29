package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.service.handle.item.QueryCreditFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.entity.xykd.QueryCreditNotify;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.QueryCreditFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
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
@Service("xykdCreditApplyNotifyServiceImpl")
public class CreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private QueryCreditFieldHandleServiceImpl queryCreditFieldHandleService;
    @Autowired
    private XykdNotifyService notifyService;

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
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
        // 查询额度
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), channel);
        QueryCreditFieldHandleVo handleVo = new QueryCreditFieldHandleVo();
        handleVo.setResult(queryCreditResponse.getResult());
        handleVo.setReasonCode(queryCreditResponse.getReasonCode());
        handleVo.setReasonMsg(queryCreditResponse.getReasonMsg());
        handleVo.setApplyNo(queryCreditResponse.getApplyNo());

        final QueryCreditNotify queryCreditNotify = QueryCreditNotify.builder()
                .applyNo(userApply.getSerial())
                .xyUserId(userApply.getCuid())
                .status(queryCreditFieldHandleService.statusConvert(handleVo))
                .refuseReason(queryCreditFieldHandleService.refuseReasonConvert(handleVo))
                .build();

        notifyService.notify(channel, egressAlias, "creditResultNotify", creditResultNotify, appId, queryCreditNotify);
    }

}
