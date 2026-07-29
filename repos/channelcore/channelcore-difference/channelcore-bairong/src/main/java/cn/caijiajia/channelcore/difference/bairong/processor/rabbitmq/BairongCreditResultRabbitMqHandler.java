package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongQueryCreditResponse;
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
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;

/**
 * 百融授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】百融授信结果通知")
public class BairongCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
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

    /**
     * 百融结算授信结果
     * @param request 授信结果
     * @return 授信处理结果
     * @throws ServiceException
     */
    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("百融接收授信结果消息:{}", JSONObject.toJSON(request));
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

        if (StringUtils.isBlank(request.getResult())) {
            log.info("百融授信结果通知->API自有消息处理.uid:{} channel:{} ", uid, channel);
            // 进件未落 bus_user_apply 且 pipeline是done状态，需要通知 ppd 可以重复进件
            BairongCreditResultNotifyBo notifyBo = BairongCreditResultNotifyBo.builder().build();
            notifyBo.setApplyId(Integer.parseInt(request.getSerial()));
            notifyBo.setStatus(6004);
            notifyBo.setRejectReason(7);//7-风控拒绝
            //通知第三方
            this.egressPost(channel, notifyBo);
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
        BairongCreditResultNotifyBo notifyBo = BairongCreditResultNotifyBo.builder().build();
        //封装授信查询数据体
        notifyBo.setApplyId(Integer.parseInt(queryCreditResponse.getApplyNo()));
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setStatus(6002);
            BairongQueryCreditResponse.AmountOption amountOption = new BairongQueryCreditResponse.AmountOption();
            amountOption.setMin(queryCreditResponse.getMinAmount()/100);
            amountOption.setMax(queryCreditResponse.getMaxAmount()/100);
            amountOption.setStep(queryCreditResponse.getRangeAmount());
            //支持的期数
            JSONArray jsonArray = channelParam.getJSONArray("stageList");
            //支持的期数
            List<Integer> stageList = jsonArray.toJavaList(Integer.class);
            amountOption.setPeriods(stageList);
            notifyBo.setAmountOption(Lists.newArrayList(amountOption));
            notifyBo.setTotalAmount(queryCreditResponse.getLimit());
            notifyBo.setSurplusAmount(queryCreditResponse.getMaxAmount());
            notifyBo.setYearRate(String.format("%.4f",queryCreditResponse.getLoanRate().get(0)*100));
            notifyBo.setCreditEndTime(Optional.ofNullable(queryCreditResponse.getExpiryTime()).map(Date::getTime).orElse(null));
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setStatus(6003);
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setStatus(6004);
            notifyBo.setRejectReason(7);//7-风控拒绝
        }

        //通知第三方
        this.egressPost(channel,notifyBo);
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
    private void egressPost(String channel,BairongCreditResultNotifyBo notifyBo){
        //通知第三方
        BairongNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", notifyBo, BairongNotifOutDTO.class);
        if (notifOut==null||notifOut.getCode()!=0) {
            if (notifOut != null && notifOut.getCode() == 50003) {
                logger.info("BRYC 进件回调联通结果消息 {}" , notifOut.getMessage());
            }else {
                throw new ServiceException(new RuntimeException(notifOut.getMessage()));
            }
        }
    }

}
