package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoQueryCreditResponse;
import cn.caijiajia.channelcore.difference.vivo.util.VivoCreditUtil;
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
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;

/**
 * VIVO授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】VIVO授信结果通知")
public class VivoCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME = "20990101 000000";
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }


    /**
     * 授信状态
     * 00：成功
     * 01：处理中
     * 02：失败
     * 03：永久拒绝
     * 04：已有授信重复申请
     * */
    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("VIVO接收授信结果消息:{}", JSONObject.toJSONString(request));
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
        VivoRequestBody requestBody = VivoRequestBody.builder().build();
        VivoQueryCreditResponse data = VivoQueryCreditResponse.builder().build();
        requestBody.setData(data);
        VivoQueryCreditResponse.LoanUserInfo loanUserInfo = new VivoQueryCreditResponse.LoanUserInfo();
        data.setLoanUserInfo(loanUserInfo);
        data.setOpenId(userApplyLog.getCuid());
        if (StringUtils.isBlank(request.getResult())) {
            log.info("vivo授信结果通知->API自有消息处理.uid:{} channel:{} ", uid, channel);
            // 进件未落 bus_user_apply 且 pipeline是done状态，需要通知 ppd 可以重复进件
            //封装授信查询数据体
            data.setCreditRefNo(userApplyLog.getSerial());
            data.setPartnerCreditRefNo(userApplyLog.getLawId());
            data.setPartnerOpenId(userApplyLog.getCuid());
            data.setStatus("02");
            loanUserInfo.setAccountStatus(4);
//                data.setPartnerBusinessTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            VivoQueryCreditResponse.RefuseDetail refuseDetail = VivoQueryCreditResponse.RefuseDetail.builder()
                    .refuseCode("14")
                    .refuseMsg("其他信息存在异常拒绝")
                    .ifReApply("1")
                    .reApplyDate(DateUtil.convert2Str(DateUtil.getNewDate(), DateUtil.NYR))    //可再次申请日期 ,参看ifReApply =1 时必传，ifReApply =0 时 不传
                    .ifRework("0")
                    .build();
            data.setRefuseDetail(refuseDetail);

            //通知第三方
            VivoNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", requestBody, VivoNotifOutDTO.class);
            if (notifOut.getBizContent() == null || !notifOut.getBizContent().equals("Y")) {
                throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
            }
            return convertToDto(null);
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
        //封装授信查询数据体
        data.setCreditRefNo(queryCreditResponse.getApplyNo());
        data.setPartnerCreditRefNo(queryCreditResponse.getLawId());
        data.setPartnerOpenId(queryCreditResponse.getUserId());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("00");
            data.setPartnerBusinessTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            //用户信息
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            List<Float> loanDayRates = queryCreditResponse.getLoanDayRate();
            loanUserInfo.setDayInterest(String.format("%.6f",loanDayRates.get(loanDayRates.size() - 1)));
            loanUserInfo.setYearInterest(String.format("%.6f",loanRates.get(loanRates.size() - 1)));
            loanUserInfo.setAccountStatus(2);
            VivoQueryCreditResponse.LimitInfo limitInfo = new VivoQueryCreditResponse.LimitInfo();
            loanUserInfo.setLimitInfo(limitInfo);
            limitInfo.setLimitStatus(VivoCreditUtil.getLimitStatus(queryCreditResponse.getExpiryTime()));
            limitInfo.setTotalLimit(queryCreditResponse.getLimit());
            limitInfo.setRemainLimit(queryCreditResponse.getMaxAmount());
            limitInfo.setLimitType("1");
            limitInfo.setExpireDate(VivoCreditUtil.getCreditExpireDate(queryCreditResponse.getExpiryTime()));
            limitInfo.setUpdateDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("01");
            loanUserInfo.setLimitType("4");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("03");
            loanUserInfo.setLimitType("4");
            data.setPartnerBusinessTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            VivoQueryCreditResponse.RefuseDetail refuseDetail = VivoQueryCreditResponse.RefuseDetail.builder()
                    .refuseCode("14")
                    .refuseMsg("其他信息存在异常拒绝")
                    .ifReApply("0")
                    .ifRework("0")
                    .build();
            data.setRefuseDetail(refuseDetail);
        }
        //通知第三方
        VivoNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", requestBody, VivoNotifOutDTO.class);
        if (notifOut.getBizContent()==null||!notifOut.getBizContent().equals("Y")) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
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
