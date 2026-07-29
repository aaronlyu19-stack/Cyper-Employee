package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfQuotaStatus;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】翼支付调额通知")
public class YzfQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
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
        logger.info("翼支付调额消息:{}", JSONObject.toJSONString(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", new Object[]{queryCreditResponse.getApplyNo()});
            throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        UserApply userApply = new UserApply();
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);

        AdjustLimitList adjustLimit=request.getAdjustLimitList();
        AdjustPriceList adjustPrice=request.getAdjustPriceList();
        String changeType = YzfQuotaStatus.PROLONG_PERIOD.getCode();;
        if(adjustLimit!=null && StringUtils.contains(adjustLimit.getAdjustReason(),Constants.QUOTA_ADJUST_REASON)){
            changeType = adjustLimit.getChangeType().contains(Constants.QUOTA_CHANGE_TYPE_UP) ? YzfQuotaStatus.LIMIT_UP.getCode() : YzfQuotaStatus.LIMIT_DOWN.getCode();
        }
        if(adjustPrice!=null){
            changeType = YzfQuotaStatus.RATE_CHANGE.getCode();
        }
        List<YzfLimitChangeNotifyBo.RateInfo> rateList = new ArrayList<>();
        YzfLimitChangeNotifyBo.RateInfo rateInfo = new YzfLimitChangeNotifyBo.RateInfo();
        rateInfo.setRateUnit("1");
        rateInfo.setRate(String.format("%.2f", queryCreditResponse.getLoanRate().get(0)));
        rateInfo.setPeriod("9999");
        rateList.add(rateInfo);
        YzfLimitChangeNotifyBo notify = YzfLimitChangeNotifyBo.builder()
                .applyNo(queryCreditResponse.getApplyNo())
                .updateLimit(queryCreditResponse.getLimit())
                .effectiveDate(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .changeType(changeType)
                .rateList(rateList)
                .expiryDate(Objects.nonNull(queryCreditResponse.getExpiryTime())?DateUtil.convert2Str(queryCreditResponse.getExpiryTime(), DateUtil.STANDARD_DATE_TIME_FORMAT):null)
                .build();

        //调额通知第三方
        YzfNotifOutDTO outDto = commonService.
                egressPost(request.getChannel(), "availableQuotaChangeNotify", notify, YzfNotifOutDTO.class);
        if (outDto.getSuccess() != true) {
            logger.warn("调额通知返回结果非成功! 结果:" + outDto.getSuccess() + ";内容:" + outDto.getResult());
            throw new ServiceException(new RuntimeException(outDto.getErrorMsg()));
        }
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
