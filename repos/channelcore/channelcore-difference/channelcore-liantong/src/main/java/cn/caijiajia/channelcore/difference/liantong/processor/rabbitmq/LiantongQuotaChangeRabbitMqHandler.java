package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RabbitMqHandler(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】联通调额通知")
public class LiantongQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME = "20990101";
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
        logger.info("联通调额消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
            throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        Integer oldLimit=applyLocalData.getCreditLimit();
        logger.info("旧的用户额度是：{}",oldLimit);
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            UserApply userApply = new UserApply();
            userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
            userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        }
        //将cuid放入threadLocal方便加密层取值
        HttpReqContextLocal.get().getArguments().put("cuid", applyLocalData.getCuid());

        LiantongLimitChangeNotifyBo notifyBo = LiantongLimitChangeNotifyBo.builder().build();
        notifyBo.setCreditNo(queryCreditResponse.getApplyNo());
        notifyBo.setHzfCreditNo(queryCreditResponse.getLawId());
        notifyBo.setHzfUserNo(applyLocalData.getUid());
        notifyBo.setStatus("U");
        notifyBo.setUpdateTime(DateUtil.convert2Str(new Date(), DateUtil.NYR));
        //用户额度信息
        List<Float> loanRates = queryCreditResponse.getLoanRate();
        notifyBo.setCreditAmount(queryCreditResponse.getLimit());
        notifyBo.setCreditAmountHis(oldLimit);
        notifyBo.setExpireDate(VALIDATE_TIME);
        notifyBo.setExpireDateHis(VALIDATE_TIME);
        notifyBo.setInterestRate(String.format("%.4f", loanRates.get(loanRates.size() - 1)));
        notifyBo.setInterestType("1");
        notifyBo.setInterestRateHis("");
        notifyBo.setInterestTypeHis("1");

        //通知第三方
        LiantongNotifOutDTO notifOut = commonService.egressPost(channel, "availableQuotaChangeNotify", notifyBo, LiantongNotifOutDTO.class);
        if (notifOut == null || !"0000".equals(notifOut.getCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getMsg()));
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
