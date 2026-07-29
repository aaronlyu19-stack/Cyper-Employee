package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCallBackService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 小赢卡贷调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.DXM_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】度小满调额通知")
public class DxmQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private DxmCallBackService dxmCallBackService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request) throws BizException {
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("度小满调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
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

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                .data(DxmRequest.RequestData.builder()
                        .reqSn(UuidUtil.uuid())
                        .timestamp(String.valueOf(new Date().getTime()))
                        .bizMsg(buildAvailableQuotaChangeNotify(queryCreditResponse))
                        .build())
                .bizType("institutionReoffer")
                .build(), "availableQuotaChangeNotify", availableQuotaChangeNotify, egressAlias);


        return RabbitMqProcessResponse.builder().build();
    }

    private DxmAvailableQuotaChangeNotify buildAvailableQuotaChangeNotify(QueryCreditResponse queryCreditResponse) {
        return DxmAvailableQuotaChangeNotify.builder()
                .prcid(queryCreditResponse.getIdentificationNo())
                .customerId(Long.valueOf(queryCreditResponse.getUserId()))
                .transactionId(queryCreditResponse.getApplyNo())
                .scenarioTypeOrg("1")
                .occurTimeOrg(DateUtil.convert2Str(new Date(),DateUtil.STANDARD_DATE_TIME_FORMAT))
                .build();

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
