package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.credit.DefaultCreditResultNotifyBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import javax.annotation.Resource;

/**
 * 授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeKey = "channelcore.queue.auditResultMsg",describe = "【消息】授信结果通知")
public class CreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

    /**
     * api改造后新版本渠道
     */
    private static final String CHANNEL_NEW_VERSION = "newVersion";

    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
    	String logJsonStr = JSON.toJSONString(request);
        logger.info("接收授信结果消息:{}", logJsonStr);
        String channel=HttpReqContextLocal.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        if (null==channelParam) {
            log.warn("授信结果通知->非api渠道:{}..",channel);
            return RabbitMqProcessResponse.builder().build();
        }

        if (Indicator.Y.name().equals(channelParam.getString(CHANNEL_NEW_VERSION))) {
            log.info("授信结果通知忽略->新版本渠道:{}..",channel);
            return RabbitMqProcessResponse.builder().build();
        }

        String uid=request.getUid();
        UserApply ua=creditQueryService.getUserApply(uid,channel);
        if(null==ua){
            log.info("修改授信结果通知->未查询到授信结果.uid:{} channel:{} ",uid,channel);
            return RabbitMqProcessResponse.builder().build();
        }
        //修改授信结果
        creditResultService.updateCreditStatus(ua.getId(),request.getResult(),request.getUid(),channel);
        //查询授信信息
        QueryCreditResponse queryCreditResponse =creditQueryService.creditQuery(ua.getUid(),channel);
        DefaultCreditResultNotifyBo notifyBo=new DefaultCreditResultNotifyBo();
        BeanUtils.copyProperties(queryCreditResponse,notifyBo);

        //通知第三方
        commonService.egressPost(channel, "creditResultNotify", notifyBo, null);


        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
