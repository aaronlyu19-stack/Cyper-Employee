package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongQueryCreditResponse;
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
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 联通授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】联通授信结果通知")
public class LiantongCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME = "20990101";
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    @Resource
    private IUserService userService;
    @Resource
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("联通接收授信结果消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (null == channelParam) {
            log.warn("授信结果通知->非api渠道:{}..", channel);
            return RabbitMqProcessResponse.builder().build();
        }
        String uid = request.getUid();
        UserInfo userInfo = userService.queryByUid(uid);
        if (null == userInfo) {
            log.warn("授信结果通知->非api用户:{}..", uid);
            return RabbitMqProcessResponse.builder().build();
        } else {
            //将cuid放入threadLocal方便加密层取值
            HttpReqContextLocal.get().getArguments().put("cuid", userInfo.getCuid());
        }

        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid,channel);
        if(null==userApplyLog){
            return RabbitMqProcessResponse.builder().build();
        }

        LiantongCreditResultNotifyBo notifyBo = LiantongCreditResultNotifyBo.builder().build();
        if (StringUtils.isBlank(request.getResult())) {
            notifyBo.setCreditNo(request.getSerial());
            notifyBo.setHzfCreditNo(request.getLawId());
            notifyBo.setStatus("F");
            notifyBo.setResultCode("C002");
            notifyBo.setResultMsg("提交风控失败");
            notifyBo.setCreditTime(DateUtil.convert2Str(userApplyLog.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
            //通知第三方
            LiantongNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", notifyBo, LiantongNotifOutDTO.class);
            if (notifOut == null || !"0000".equals(notifOut.getCode())) {
                throw new ServiceException(new RuntimeException(notifOut.getMsg()));
            }
            return RabbitMqProcessResponse.builder().build();
        }

        UserApply ua = creditQueryService.getUserApply(uid, channel);
        Assert.notNull(ua, "消息不合法,需要等待进件pipeline执行完成 uid:{} channel:{}", uid,channel);

        //修改授信结果
        try {
            creditResultService.updateCreditStatus(ua.getId(), request.getResult(), request.getUid(), channel);
        } catch (ServiceException e) {
            logger.warn("授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
            return RabbitMqProcessResponse.builder().build();
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
        //封装授信查询数据体
        notifyBo.setCreditNo(queryCreditResponse.getApplyNo());
        notifyBo.setHzfCreditNo(queryCreditResponse.getLawId());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setStatus("S");
            notifyBo.setCreditTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
            //用户额度信息
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            LiantongQueryCreditResponse.UserLimitInfo userLimitInfo = new LiantongQueryCreditResponse.UserLimitInfo();
            notifyBo.setCreditAmount(queryCreditResponse.getLimit());
            notifyBo.setStartLoanAmount(queryCreditResponse.getMinAmount());
            notifyBo.setEffectiveDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SECOND_DATE_FORMAT));
            notifyBo.setExpireDate(VALIDATE_TIME);
            notifyBo.setInterestRate(String.format("%.4f", loanRates.get(loanRates.size() - 1)));
            notifyBo.setInterestType("1");
            notifyBo.setHzfCreditNo(queryCreditResponse.getLawId());
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            //授信中
            notifyBo.setStatus("M");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setStatus("F");
            notifyBo.setResultCode(queryCreditResponse.getReasonCode());
            notifyBo.setResultMsg("授信失败");
            notifyBo.setCreditTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        }

        //通知第三方
        LiantongNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", notifyBo, LiantongNotifOutDTO.class);
        if (notifOut == null || !"0000".equals(notifOut.getCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getMsg()));
        }
        return convertToDto(null);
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
