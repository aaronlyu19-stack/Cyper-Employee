package cn.caijiajia.channelcore.openapi.mq.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import cn.caijiajia.channelcore.openapi.constant.xykd.QuotaChangeType;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.RouteKey.AVAILABLE_QUOTA_CHANGE_NOTIFY;

/**
 * 你我贷调额
 */
@RabbitMqHandler(routeName = SystemConstant.NWD_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】NWD调额通知")
public class NwdQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest availableQuotaChangeRabbitMqRequest) throws BizException {

    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request) throws ServiceException {
        // 记录调额消息日志
        logger.info("{} 调额消息:{}", request.getChannel(), JSONObject.toJSON(request));

        // 查询用户的授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
            throw new BizException("非法的状态!");
        }

        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);

        AdjustLimitList adjustLimit = request.getAdjustLimitList();

       String quotaStatus = NwdQuotaStatus.NORMAL.getCode();
        if (Objects.nonNull(adjustLimit) && StringUtils.isNotEmpty(adjustLimit.getChangeType())) {
            String changeType = adjustLimit.getChangeType();
            quotaStatus = changeType.contains(Constants.QUOTA_CHANGE_TYPE_UP) ? NwdQuotaStatus.INCREASE.getCode() : NwdQuotaStatus.DECREASE.getCode();
        }

        // 构建可用额度变更通知对象
        NwdAvailableQuotaChangeNotify notify = NwdAvailableQuotaChangeNotify.builder()
                .applyNo(queryCreditResponse.getApplyNo())
                .quotaStatus(quotaStatus)
                .creditAmount(queryCreditResponse.getLimit())
                .remainAmount(queryCreditResponse.getMaxAmount())
                .build();

        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        // 解析渠道配置中的调额通知和渠道别名
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发送调价通知
        configNotifyService.egressPost(request.getChannel(), egressAlias, AVAILABLE_QUOTA_CHANGE_NOTIFY, availableQuotaChangeNotify,
                JSON.toJSONString(notify), Maps.newHashMap(), null, true);

        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Response convertToDto(Object o) {
        return RabbitMqProcessResponse.builder().build();
    }
}
