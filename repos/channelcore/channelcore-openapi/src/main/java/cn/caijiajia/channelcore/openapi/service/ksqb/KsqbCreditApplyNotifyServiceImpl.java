package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.constants.InterfaceTypeEnum;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.CREDIT_RESULT_NOTIFY;
import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class KsqbCreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private InterfaceService interfaceService;

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
    /**
     * 通知相关方关于用户的信用结果。
     *
     * @param result 信用评估的结果字符串
     * @param userApiAccount 用户的API账户信息
     * @param userApply 用户的申请信息
     * @param userApplylog 用户申请的操作日志
     * @throws ServiceException 如果结果字符串为空、用户申请信息或用户申请日志为空，抛出服务异常
     */
    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        // 校验参数是否合法
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        String channel = userApply.getChannel();
        // 查询授信结果
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), channel);
        // 获取渠道配置，用于通知设置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        String creditResultNotify = channelConfig.getCreditConfig().getCreditResultNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(channel, InterfaceTypeEnum.HTTP_OUT.name(), CREDIT_RESULT_NOTIFY);
        String notifyData = configNotifyService.convertInner2Outer(interfaceConfig,channel,JSON.toJSONString(queryCreditResponse));
        JSONObject notifyBody = JSONObject.parseObject(notifyData);
        if(!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())){
            JSONPath.set(notifyBody,"$.data.rate_list",null);
        }

        // 发送信用结果通知
        configNotifyService.egressPost(channel, egressAlias, CREDIT_RESULT_NOTIFY, creditResultNotify, JSON.toJSONString(notifyBody)
                , Maps.newHashMap(), null, false);
    }

}
