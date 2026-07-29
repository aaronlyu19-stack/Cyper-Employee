package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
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
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;

@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】京东调额通知")
public class JingdongQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApiDictService apiDictService;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }


    @Override
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("京东调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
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
        AdjustPriceList adjustPrice = request.getAdjustPriceList();
        String changeType = null;
        String notifyType = null;
        if (adjustLimit != null) {
            changeType = "AMOUNT_ONLY";
            notifyType = adjustLimit.getChangeType().contains("UP") ? "INCREASE" : "REDUCE";
        }
        Double preFeeValue = queryCreditResponse.getLoanRate().get(0).doubleValue();
        if (adjustPrice != null) {
            changeType = "RATE_ONLY";
            notifyType = adjustPrice.getMsgType().contains("UP") ? "INCREASE" : "REDUCE";
            //如果是调价，重新赋值调价后的利率
            preFeeValue = adjustPrice.getPreFeeValue();

        }
        List<String> loanTerms = queryCreditResponse.getLoanTerm().stream().map(loanTerm -> {
            return String.valueOf(loanTerm);
        }).collect(Collectors.toList());
        JingdongLimitChangeNotifyBo notify = JingdongLimitChangeNotifyBo.builder()
                .changeType(changeType)
                .applyNo(queryCreditResponse.getApplyNo())
                .userId(queryCreditResponse.getUserId())
                .supportPeriodBefore(String.join(",", loanTerms))
                .supportPeriodAfter(String.join(",", loanTerms))
                .totalAmountBefore(applyLocalData.getCreditLimit())
                .totalAmount(queryCreditResponse.getLimit())
                .loanSurplusAmount(queryCreditResponse.getMaxAmount())
                .notifyType(notifyType)
                .annualRateBefore(String.format("%.6f", preFeeValue))
                .annualRate(String.format("%.6f", queryCreditResponse.getLoanRate().get(0).doubleValue()))
                .dailyInterestRateBefore(NumberUtil.yearRate2dayRate(preFeeValue,6).toString())
                .dailyInterestRate(NumberUtil.yearRate2dayRate(queryCreditResponse.getLoanRate().get(0),6).toString())
                .changeTime(DateUtil.convertSimpleTimeString(new Date()))
                .changeOperator("HB")
                .expiryTime(DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DATE_TIME_FORMAT))
                .build();

        if (adjustLimit != null) {
            notify.setChangeAmount(Math.abs(applyLocalData.getCreditLimit() - queryCreditResponse.getLimit()));
        }
        if (adjustPrice != null) {
            notify.setAnnualRate(String.format("%.6f", queryCreditResponse.getLoanRate().get(0).doubleValue()));
            notify.setDailyInterestRate(NumberUtil.yearRate2dayRate(queryCreditResponse.getLoanRate().get(0),6).toString());
        }
        //调额通知第三方
        JingdongResponseBody notifOut = commonService.egressPost(request.getChannel(), "availableQuotaChangeNotify",
                notify, JingdongResponseBody.class);
        if (notifOut.getBizInfo() == null || !RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            final boolean errorIgnore = apiDictService.notifyErrorIgnore(request.getChannel(), notifOut.getBizInfo().getBizMsg());
            if (!errorIgnore) {
                throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
            }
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
