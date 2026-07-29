package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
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
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】百融调额通知")
public class BairongQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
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
        logger.info("百融调额调价消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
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
        BairongLimitChangeNotifyBo notifyBo = BairongLimitChangeNotifyBo.builder().build();
        //封装调额调价数据体
        notifyBo.setApplyId(Integer.parseInt(queryCreditResponse.getApplyNo()));
        notifyBo.setAdjustDate(new Date().getTime());
        notifyBo.setTotalAmount(queryCreditResponse.getLimit());
        notifyBo.setOrginTotalAmount(applyLocalData.getCreditLimit());
        notifyBo.setSurplusAmount(queryCreditResponse.getMaxAmount());
        //变更前剩余可用根据变更后得可用额度运算
        notifyBo.setOrginSurplusAmount(queryCreditResponse.getMaxAmount()-(queryCreditResponse.getLimit()-applyLocalData.getCreditLimit()));
        notifyBo.setYearRate(String.format("%.4f",queryCreditResponse.getLoanRate().get(0)*100));
        notifyBo.setOrginYearRate(String.format("%.4f",queryCreditResponse.getLoanRate().get(0)*100));

        AdjustLimitList adjustLimit=request.getAdjustLimitList();
        AdjustPriceList adjustPrice=request.getAdjustPriceList();
//        0：额度调增；
//        1：额度调减；
//        2：利率调增；
//        3：利率调减；
//        4：额度有效期延长；
//        5：额度有效期缩短；
//        6：额度冻结时间延长；
//        7：额度冻结时间缩短
        String adjustType= "4";
        if(adjustLimit!=null){
            if (StringUtils.isNotEmpty(adjustLimit.getChangeType()) && StringUtils.contains(adjustLimit.getAdjustReason(), Constants.QUOTA_ADJUST_REASON)) {
                adjustType=adjustLimit.getChangeType().contains("UP")?"0":"1";
            }
        }
        if(adjustPrice!=null){
            adjustType=adjustPrice.getMsgType().contains("UP")?"2":"3";
            //如果是调价，重新赋值调价后的利率
            notifyBo.setYearRate(String.format("%.4f",adjustPrice.getPostFeeValue()*100));
            notifyBo.setOrginYearRate(String.format("%.4f",adjustPrice.getPreFeeValue()*100));
        }
        notifyBo.setAdjustType(adjustType);

        BairongLimitChangeNotifyBo.AmountOption amountOption = new BairongLimitChangeNotifyBo.AmountOption();
        amountOption.setMin(queryCreditResponse.getMinAmount()/100);
        amountOption.setMax(queryCreditResponse.getMaxAmount()/100);
        amountOption.setStep(queryCreditResponse.getRangeAmount());
        //支持的期数
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        JSONArray jsonArray = channelParam.getJSONArray("stageList");
        //支持的期数
        List<Integer> stageList = jsonArray.toJavaList(Integer.class);
        amountOption.setPeriods(stageList);
        notifyBo.setAmountOption(Lists.newArrayList(amountOption));

        //通知第三方
        BairongNotifOutDTO notifOut = commonService.egressPost(channel, "availableQuotaChangeNotify", notifyBo, BairongNotifOutDTO.class);
        if (notifOut==null||notifOut.getCode()!=0) {
            if (notifOut != null && notifOut.getCode() == 50003) {
                logger.info("百融调额调价推送结果消息 {}" , notifOut.getMessage());
            }else {
                throw new ServiceException(new RuntimeException(notifOut.getMessage()));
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
