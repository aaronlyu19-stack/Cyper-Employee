package cn.caijiajia.channelcore.openapi.mq.lxj;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjLimitStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import cn.caijiajia.channelcore.openapi.entity.lxj.LxjAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.RouteKey.AVAILABLE_QUOTA_CHANGE_NOTIFY;

/**
 * 调额通知
 *
 */
@RabbitMqHandler(routeName = SystemConstant.LXJ_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】LXJ调额通知")
public class LxjQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;

    /**
     * 校验传入的请求参数是否有效。
     *
     * @param request 包含用户ID等信息的RabbitMQ请求对象，类型为LendResultRabbitMqRequest。
     * @throws BizException 如果用户信息不存在，则抛出业务异常。
     */
    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request) throws BizException {
    }

    /**
     * 处理调额消息的接口。通过接收调额请求，查询用户授信状态及信息，
     * 更新用户授信额度及到期日，并根据不同的调整类型发送相应的通知。
     *
     * @param request 调额请求信息，包含用户ID、渠道信息等。
     * @return 处理结果的响应信息。
     * @throws ServiceException 如果处理过程中出现异常。
     */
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

        Integer changeType = null;
        if (Objects.nonNull(adjustLimit) && StringUtils.isNotEmpty(adjustLimit.getChangeType()) && StringUtils.contains(adjustLimit.getAdjustReason(),Constants.QUOTA_ADJUST_REASON)) {
            String limitChangeType = adjustLimit.getChangeType();
            changeType = limitChangeType.contains(Constants.QUOTA_CHANGE_TYPE_UP) ? 1 : null;
        }

        AdjustPriceList adjustPriceList = request.getAdjustPriceList();
        if (Objects.nonNull(adjustPriceList) && StringUtils.isNotEmpty(adjustPriceList.getMsgType())) {
            String priceChangeType = adjustPriceList.getMsgType();
            changeType = priceChangeType.contains(Constants.PRICE_CHANGE_TYPE_DOWN) ? 2 : null;
        }


        // 构建可用额度变更通知对象
        LxjAvailableQuotaChangeNotify notify = LxjAvailableQuotaChangeNotify.builder()
                .userNo(queryCreditResponse.getUserId())
                .creditReqNo(queryCreditResponse.getApplyNo())
                .status(LxjLimitStatus.NORMAL.getCode())
                .creditAmt(new BigDecimal(queryCreditResponse.getLimit()))
                .availableAmt(NumberUtil.fen2Yuan(queryCreditResponse.getMaxAmount(),2))
                .maxAvailableAmt(new BigDecimal(queryCreditResponse.getMaxAmount()))
                .minAvailableAmt(new BigDecimal(queryCreditResponse.getMinAmount()))
                .creditValidTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .creditExpireTime(DateUtil.convert2Str(queryCreditResponse.getExpiryTime(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .repayMethod("2")
                .rateType("IRR")
                .rateUnit("YEAR")
                .rate(String.valueOf(queryCreditResponse.getFeeRateInfoList().get(0).getAnnualFeeRate()))
                .availableTerms(queryCreditResponse.getLoanTerm())
                .changeType(changeType)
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

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     * <p>
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
