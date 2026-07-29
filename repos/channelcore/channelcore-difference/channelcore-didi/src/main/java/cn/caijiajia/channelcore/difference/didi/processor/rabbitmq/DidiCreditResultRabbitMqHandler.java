package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiNotiOutDTO;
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
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 滴滴授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = DidiSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】滴滴授信结果通知")
public class DidiCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME = "2099-01-01 00:00:00";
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
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("滴滴接收授信结果消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (null == channelParam) {
            log.warn("授信结果通知->非api渠道:{}..", channel);
            return RabbitMqProcessResponse.builder().build();
        }
        String uid = request.getUid();
        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid, channel);
        if (null == userApplyLog) {
            return RabbitMqProcessResponse.builder().build();
        }

        if (StringUtils.isBlank(request.getResult())) {
            log.info("滴滴授信结果通知->API自有消息处理.uid:{} channel:{} ", uid, channel);
            // 进件未落 bus_user_apply 且 pipeline是done状态，需要通知 ppd 可以重复进件
            DidiCreditResultNotifyBo response = new DidiCreditResultNotifyBo();
            response.setCreditId(request.getLawId());
            response.setApplicationId(request.getSerial());
            DidiCreditResultNotifyBo.CreditBizInfo creditInfo = new DidiCreditResultNotifyBo.CreditBizInfo();
            response.setCreditInfo(creditInfo);
            response.setPartnerRcFeature("{\"partnerNewUser\":true}");
            response.setCreditResult("2");
            response.setRefusalReasons(Lists.newArrayList(DidiCreditResultNotifyBo.RefusalReason.builder().code("ZAR10").message("风控审核拒绝").build()));
            //通知第三方
            this.egressPost(channel, response);
            return RabbitMqProcessResponse.builder().build();
        }
        UserApply ua = creditQueryService.getUserApply(uid, channel);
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
        DidiCreditResultNotifyBo response = new DidiCreditResultNotifyBo();
        response.setCreditId(queryCreditResponse.getLawId());
        response.setApplicationId(queryCreditResponse.getApplyNo());
        DidiCreditResultNotifyBo.CreditBizInfo creditInfo = new DidiCreditResultNotifyBo.CreditBizInfo();
        response.setCreditInfo(creditInfo);
        response.setPartnerRcFeature("{\"partnerNewUser\":true}");
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            response.setCreditResult("1");
            creditInfo.setAmount(queryCreditResponse.getLimit());
            //用户额度信息
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            Integer yearRate = Math.round(loanRates.get(loanRates.size() - 1) * 1000000);
            creditInfo.setInterestRate(yearRate / 365);
            creditInfo.setMonthInterestRate(yearRate / 12);
            creditInfo.setYearInterestRate(yearRate);
            creditInfo.setInterestPenaltyRate(yearRate / 365);
            creditInfo.setStartDate(DateUtil.convertStandardString(new Date(queryCreditResponse.getApprovalTime())));
            creditInfo.setEndDate(VALIDATE_TIME);
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            response.setCreditResult("3");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            response.setCreditResult("2");
            response.setRefusalReasons(Lists.newArrayList(DidiCreditResultNotifyBo.RefusalReason.builder().code("ZAR10").message("风控审核拒绝").build()));
        }

        //通知第三方
        this.egressPost(channel, response);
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

    //通知第三方
    private void egressPost(String channel, DidiCreditResultNotifyBo notifyBo) {
        //通知第三方
        DidiNotiOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", notifyBo, DidiNotiOutDTO.class);
        if (notifOut == null || 10000!=notifOut.getErrorCode()) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
        }
    }

}
