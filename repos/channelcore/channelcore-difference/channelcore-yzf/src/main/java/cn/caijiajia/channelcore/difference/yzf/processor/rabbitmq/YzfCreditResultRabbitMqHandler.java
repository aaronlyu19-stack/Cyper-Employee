package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfCreditResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_INFO_MISS;

/**
 * 翼支付授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】翼支付授信结果通知")
public class YzfCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME="2099-01-01 00:00:00";
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("翼支付接收授信结果消息:{}", JSONObject.toJSONString(request));
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (null == channelParam) {
            log.warn("授信结果通知->非api渠道:{}..", channel);
            return RabbitMqProcessResponse.builder().build();
        }

        // true 切换到 ac的消息 且不是CHANNELCORE自身发送的消息
        boolean creditApplyResultSwitch = configsUtil.commonInGray(CommonGraySwitch.CREDIT_APPLY_RESULT_SWITCH, channel, request.getUid());
        if(BooleanUtils.isTrue(creditApplyResultSwitch) && !CHANNELCORE.equals(request.getSendSource())){
            logger.info("{} 授信结果消息切换到AC {}", channel,creditApplyResultSwitch);
            return RabbitMqProcessResponse.builder().build();
        }

        String uid = request.getUid();
        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid,channel);
        if(null==userApplyLog){
            return RabbitMqProcessResponse.builder().build();
        }
        YzfCreditResultNotifyBo notifyBo = YzfCreditResultNotifyBo.builder().build();
        if (StringUtils.isBlank(request.getResult())) {
            log.info("翼支付授信结果通知->API自有消息处理.uid:{} channel:{} ",uid,channel);
            notifyBo.setApplyNo(request.getSerial());
            notifyBo.setCreditReqNo(request.getLawId());
            notifyBo.setUserId(userApplyLog.getCuid());
            notifyBo.setCreditResult("FAIL");
            notifyBo.setCreditResultCode(CREDIT_INFO_MISS.getCode());
            notifyBo.setCreditResultDesc(CREDIT_INFO_MISS.getMsg());
            notifyBo.setCreditFinishDate(DateUtil.convert2Str(DateUtil.getNewDate(), DateUtil.STANDARD_DATE_TIME_FORMAT));
            //通知第三方
            commonService.egressPost(channel, "creditResultNotify", notifyBo, null);
            return RabbitMqProcessResponse.builder().build();
        }

        UserApply ua = creditQueryService.getUserApply(uid,channel);
        Assert.notNull(ua, "消息不合法,需要等待进件pipeline执行完成 uid:{} channel:{}", uid,channel);
        /////////////异步进件新加逻辑////////////////
    
        //修改授信结果
        try {
            creditResultService.updateCreditStatus(ua.getId(), request.getResult(), request.getUid(), channel);
        } catch (ServiceException e) {
            logger.warn("授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
            return RabbitMqProcessResponse.builder().build();
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);

        notifyBo.setApplyNo(queryCreditResponse.getApplyNo());
        notifyBo.setCreditReqNo(queryCreditResponse.getUserApplyPrimaryId().toString());
        notifyBo.setUserId(queryCreditResponse.getUserId());
        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
            //授信拒绝
            notifyBo.setCreditResult("FAIL");
            notifyBo.setCreditResultCode(queryCreditResponse.getReasonCode());
            notifyBo.setCreditResultDesc(queryCreditResponse.getReasonMsg());
            notifyBo.setCreditFinishDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT));
        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
            Map<String,Object> args=HttpReqContextLocal.getArgs();
            AccountsResp accountResp =(AccountsResp)args.get("account");
            List<Float> loanRate=queryCreditResponse.getLoanRate();
            notifyBo.setCreditResult("SUCCESS");
            notifyBo.setCreditExpireDate(Objects.nonNull(queryCreditResponse.getExpiryTime()) ? DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DateUtil.STANDARD_DATE_TIME_FORMAT) : null);
            notifyBo.setCreditAmount(accountResp==null?0:accountResp.getLimit());
            notifyBo.setCreditFinishDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT));
            notifyBo.setCreditRateType("YEAR");
            notifyBo.setRate(loanRate.get(0));
        }else{
            //授信中
            notifyBo.setCreditResult("APPLYING");
        }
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
