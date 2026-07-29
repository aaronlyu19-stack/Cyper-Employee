package cn.caijiajia.channelcore.openapi.mq.xykd;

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
import cn.caijiajia.channelcore.openapi.constant.xykd.QuotaChangeType;
import cn.caijiajia.channelcore.openapi.entity.xykd.QuotaChangeNotify;
import cn.caijiajia.channelcore.openapi.service.xykd.XykdNotifyService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * 小赢卡贷调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.XYKD_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】小赢卡贷调额通知")
public class QuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private XykdNotifyService notifyService;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("小赢卡贷调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        final String applyNo = queryCreditResponse.getApplyNo();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", applyNo);
            throw new BizException("非法的状态!");
        }
        // 更新本地额度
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
        if (adjustLimit == null) {
            logger.info("三方进件号:{} 调额数据为空，非法!忽略", applyNo);
            throw new BizException("非法的数据!");
        }

        Integer limitChangeType = null;
        if(StringUtils.contains(adjustLimit.getAdjustReason(), Constants.QUOTA_ADJUST_REASON)){
            if (adjustLimit.getChangeType().contains(QuotaChangeType.UP.name())) {
                limitChangeType = QuotaChangeType.UP.getCode();
            } else {
                limitChangeType = QuotaChangeType.DOWN.getCode();
            }
        }
        // 调整额度有效期
        if(StringUtils.contains(adjustLimit.getAdjustReason(), Constants.ADJUST_REASON_LIMIT_UP)){
            limitChangeType = QuotaChangeType.UP.getCode();
        }
        if (applyLocalData.getCreditLimit() == null || queryCreditResponse.getLimit() == null) {
            logger.info("三方进件号:{} 调额数据为空，非法!忽略", applyNo);
            throw new BizException("非法的数据!");
        }
        final Date expiryTime = Optional.ofNullable(queryCreditResponse.getExpiryTime()).orElse(DateUtil.defaultValidDate());
        final QuotaChangeNotify quotaChangeNotify = QuotaChangeNotify.builder()
                .applyNo(applyLocalData.getSerial())
                .xyUserId(applyLocalData.getCuid())
                .limitChangeType(limitChangeType)
                .newLimit(queryCreditResponse.getLimit())
                .oldLimit(applyLocalData.getCreditLimit())
                .remainLimit(queryCreditResponse.getMaxAmount())
                .expireDate(Optional.ofNullable(expiryTime).map(Date::toInstant).map(Instant::getEpochSecond).orElse(null))
                .build();
        // 通知第三方额度信息
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(applyLocalData.getChannel());
        final String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        final String appId = channelConfig.getChannelBaseConfig().getAppId();
        final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        notifyService.notify(request.getChannel(), egressAlias, "availableQuotaChangeNotify", availableQuotaChangeNotify, appId, quotaChangeNotify);

        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
