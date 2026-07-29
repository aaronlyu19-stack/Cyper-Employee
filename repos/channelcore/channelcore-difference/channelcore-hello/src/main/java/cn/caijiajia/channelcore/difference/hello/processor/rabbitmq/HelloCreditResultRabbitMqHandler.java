//package cn.caijiajia.channelcore.difference.hello.processor.rabbitmq;
//
//import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
//import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
//import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloCreditResultNotifyBo;
//import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
//import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
//import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
//import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
//import cn.caijiajia.channelcore.exception.BizException;
//import cn.caijiajia.channelcore.exception.ServiceException;
//import cn.caijiajia.channelcore.facade.Request;
//import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
//import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
//import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
//import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
//import cn.caijiajia.channelcore.service.common.CommonService;
//import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
//import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
//import cn.caijiajia.channelcore.service.config.ConfigsUtil;
//import cn.caijiajia.channelcore.utils.NumberUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.collect.ImmutableMap;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Map;
//
///**
// * 哈啰授信结果推送处理器
// */
//@Slf4j
//@RabbitMqHandler(routeName = HelloSystemConstant.RouteName_Code,routeKey = "channelcore.queue.auditResultMsg",describe = "【消息】哈啰授信结果通知")
//public class HelloCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
//
//    public static final String VALIDATE_TIME="2099-01-01 00:00:00";
//    public static final Map<String,Integer> creditStatus= ImmutableMap.of(RespChannelCoreCode.STATUS_S.getCode(),0,
//            RespChannelCoreCode.STATUS_F.getCode(),1,
//            RespChannelCoreCode.STATUS_P.getCode(),2);
//
//    @Resource
//    private ICreditResultService creditResultService;
//    @Resource
//    private ICreditQueryService creditQueryService;
//    @Resource
//    private CommonService commonService;
//    @Resource
//    private ConfigsUtil configsUtil;
//    @Override
//    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {
//
//    }
//
//    @Override
//    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
//        logger.info("哈啰接收授信结果消息:{}", JSONObject.toJSON(request));
//        String channel=HttpReqContextLocal.getChannel();
//        JSONObject channelParam=configsUtil.getChannelParam(channel);
//        if (null==channelParam) {
//            log.warn("哈啰授信结果通知->非api渠道:{}..",channel);
//            return RabbitMqProcessResponse.builder().build();
//        }
//        String uid=request.getUid();
//        UserApply ua=creditQueryService.getUserApply(uid,channel);
//        if(null==ua){
//            log.info("哈啰修改授信结果通知->未查询到授信结果.uid:{} channel:{} ",uid,channel);
//            return RabbitMqProcessResponse.builder().build();
//        }
//
//        //修改授信结果
//        try {
//            creditResultService.updateCreditStatus(ua.getId(),request.getResult(),request.getUid(),channel);
//        } catch (ServiceException e) {
//            logger.warn("授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
//            return RabbitMqProcessResponse.builder().build();
//        }
//        //查询授信信息
//        QueryCreditResponse queryCreditResponse =creditQueryService.creditQuery(ua.getUid(),channel);
//
//        HelloCreditResultNotifyBo notifyBo=new HelloCreditResultNotifyBo();
//        notifyBo.setResult(HelloCreditResultRabbitMqHandler.creditStatus.get(queryCreditResponse.getResult()));
//        notifyBo.setCreditApplyId(ua.getSerial());
//
//        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
//            //授信拒绝
//            notifyBo.setInValidateTime(HelloCreditResultRabbitMqHandler.VALIDATE_TIME);
//            notifyBo.setMsg(queryCreditResponse.getReasonMsg());
//        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
//            //授信成功
//            Map<String,Object> args=HttpReqContextLocal.getArgs();
//            AccountsResp accountResp =(AccountsResp)args.get("account");
//            List<Float> loanRate=queryCreditResponse.getLoanRate();
//            BigDecimal intRate=NumberUtil.multiply(loanRate.get(0),10000);
//
//            notifyBo.setValidateTime(HelloCreditResultRabbitMqHandler.VALIDATE_TIME);
//            notifyBo.setIntRate(intRate.intValue());
//            notifyBo.setCreditQuota(accountResp.getLimit());
//            notifyBo.setAvailableQuota(accountResp.getAvailableLimit());
//            notifyBo.setPeriod(queryCreditResponse.getLoanTerm());
//        }
//
//        //通知第三方
//        commonService.egressPost(channel, "creditResultNotify", notifyBo, null);
//
//
//        return RabbitMqProcessResponse.builder().build();
//
//    }
//
//
//    @Override
//    public Object convertToDo(Request request) {
//        return null;
//    }
//
//    @Override
//    public RabbitMqProcessResponse convertToDto(Object value) {
//        return RabbitMqProcessResponse.builder().build();
//    }
//
//}
