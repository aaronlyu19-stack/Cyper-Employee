package cn.caijiajia.channelcore.difference.tckj.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.QuotaChangeType;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.RateChangeType;
import cn.caijiajia.channelcore.difference.tckj.entity.notify.TckjQuotaChangeNotifyReq;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 58同城调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】58同城调额通知")
public class TckjQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IUserService userService;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }

    @Override
    @Transactional(rollbackFor = {Exception.class, BizException.class}, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("58同城调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        final String applyNo = queryCreditResponse.getApplyNo();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", applyNo);
            throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        // 更新本地额度
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
        // 更新本地额度有效期
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);

        TckjQuotaChangeNotifyReq tckjQuotaChangeNotifyReq = new TckjQuotaChangeNotifyReq();
        tckjQuotaChangeNotifyReq.setRequestId(request.getMq_request_id());
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(request.getChannel(), applyLocalData.getLawid(), CommonGraySwitch.CREDIT_CONFIG);
        tckjQuotaChangeNotifyReq.setOrgId(Long.valueOf(channelConfig.getChannelBaseConfig().getProductId()));

        List<LendOrder> orders = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(applyLocalData.getCuid(), request.getChannel());
        if (CollectionUtils.isNotEmpty(orders)) {
            tckjQuotaChangeNotifyReq.setOrderId(Long.valueOf(orders.get(0).getSerial()));
        }
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo != null) {
            tckjQuotaChangeNotifyReq.setPhone(userInfo.getMobile());
            tckjQuotaChangeNotifyReq.setIdCard(userInfo.getMd5());
        }
        tckjQuotaChangeNotifyReq.setRateChangeType(RateChangeType.NO_CHANGE.getCode());
        tckjQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.NO_CHANGE.getCode());
        AdjustLimitList adjustLimit = request.getAdjustLimitList();
        AdjustPriceList adjustPrice = request.getAdjustPriceList();
        if (adjustLimit != null) {
            if (applyLocalData.getCreditLimit() == null || queryCreditResponse.getLimit() == null) {
                logger.info("三方进件号:{} 调额数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
            if (applyLocalData.getCreditLimit().equals(queryCreditResponse.getLimit())) {
                logger.info("三方进件号:{} 调额未发生变化，忽略", applyNo);
            } else {
                if (adjustLimit.getChangeType().contains("UP")) {
                    tckjQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.CHANGE_UP.getCode());
                } else {
                    tckjQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.CHANGE_DOWN.getCode());
                }
                tckjQuotaChangeNotifyReq.setOldQuota(Long.valueOf(applyLocalData.getCreditLimit()));
                tckjQuotaChangeNotifyReq.setNewQuota(Long.valueOf(queryCreditResponse.getLimit()));
            }
        }
        if (adjustPrice != null) {
            if (adjustPrice.getPreFeeValue() == null || CollectionUtils.isEmpty(queryCreditResponse.getLoanRate())) {
                logger.info("三方进件号:{} 调价数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
            if (adjustPrice.getMsgType().contains("UP")) {
                tckjQuotaChangeNotifyReq.setRateChangeType(RateChangeType.CHANGE_UP.getCode());
            } else {
                tckjQuotaChangeNotifyReq.setRateChangeType(RateChangeType.CHANGE_DOWN.getCode());
            }
            //如果是调价，重新赋值调价后的利率
            tckjQuotaChangeNotifyReq.setOldRate(new BigDecimal(adjustPrice.getPreFeeValue().intValue() / 100));
            tckjQuotaChangeNotifyReq.setNewRate(new BigDecimal(queryCreditResponse.getLoanRate().get(0).intValue() / 100));
        }
        if (RateChangeType.NO_CHANGE.getCode().equals(tckjQuotaChangeNotifyReq.getRateChangeType())
                && QuotaChangeType.NO_CHANGE.getCode().equals(tckjQuotaChangeNotifyReq.getQuotaChangeType())) {
            logger.info("三方进件号:{} 调额和调价均未发生变化，忽略", applyNo);
            return RabbitMqProcessResponse.builder().build();
        }
        commonService.egressPostForm(SystemChannel.TCKJ.getChannel(), "availableQuotaChangeNotify", tckjQuotaChangeNotifyReq, null, null);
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
