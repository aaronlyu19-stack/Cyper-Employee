package cn.caijiajia.channelcore.difference.tcfq.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tcfq.constants.credit.QuotaChangeType;
import cn.caijiajia.channelcore.difference.tcfq.constants.credit.RateChangeType;
import cn.caijiajia.channelcore.difference.tcfq.entity.notify.TcfqQuotaChangeNotifyReq;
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
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 甜橙分期调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】甜橙分期调额通知")
public class TcfqQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("甜橙分期调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        final String applyNo = queryCreditResponse.getApplyNo();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", applyNo);
            throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            UserApply userApply = new UserApply();
            userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
            userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        }

        TcfqQuotaChangeNotifyReq tcfqQuotaChangeNotifyReq = new TcfqQuotaChangeNotifyReq();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(request.getChannel(), applyLocalData.getLawid(), CommonGraySwitch.CREDIT_CONFIG);
        tcfqQuotaChangeNotifyReq.setOrgId(channelConfig.getChannelBaseConfig().getProductId());
        AdjustLimitList adjustLimit = request.getAdjustLimitList();
        AdjustPriceList adjustPrice = request.getAdjustPriceList();
        if (adjustLimit != null) {
            if (adjustLimit.getChangeType().contains("UP")) {
                tcfqQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.CHANGE_UP.getCode());
            } else {
                tcfqQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.CHANGE_DOWN.getCode());
            }
            if (applyLocalData.getCreditLimit() == null || queryCreditResponse.getLimit() == null) {
                logger.info("三方进件号:{} 调额数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
            tcfqQuotaChangeNotifyReq.setOldQuota(Long.valueOf(applyLocalData.getCreditLimit()));
            tcfqQuotaChangeNotifyReq.setNewQuota(Long.valueOf(queryCreditResponse.getLimit()));
            tcfqQuotaChangeNotifyReq.setRateChangeType(RateChangeType.NO_CHANGE.getCode());
        }
        if (adjustPrice != null) {
            if (adjustPrice.getMsgType().contains("UP")) {
                tcfqQuotaChangeNotifyReq.setRateChangeType(RateChangeType.CHANGE_UP.getCode());
            } else {
                tcfqQuotaChangeNotifyReq.setRateChangeType(RateChangeType.CHANGE_DOWN.getCode());
            }
            //如果是调价，重新赋值调价后的利率
            if (adjustPrice.getPreFeeValue() == null || CollectionUtils.isEmpty(queryCreditResponse.getLoanRate())) {
                logger.info("三方进件号:{} 调价数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
            tcfqQuotaChangeNotifyReq.setOldRate(new BigDecimal(adjustPrice.getPreFeeValue().intValue() / 100));
            tcfqQuotaChangeNotifyReq.setNewRate(new BigDecimal(queryCreditResponse.getLoanRate().get(0).intValue() / 100));
            tcfqQuotaChangeNotifyReq.setQuotaChangeType(QuotaChangeType.NO_CHANGE.getCode());

        }
        //调额通知第三方
        commonService.egressPost(request.getChannel(), "availableQuotaChangeNotify", tcfqQuotaChangeNotifyReq, null);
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
