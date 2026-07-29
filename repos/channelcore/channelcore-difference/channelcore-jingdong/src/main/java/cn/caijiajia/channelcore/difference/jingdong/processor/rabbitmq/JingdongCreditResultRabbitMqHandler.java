package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.constant.ResponseCode;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.AbsFactoryBaseResponse;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.CreditApplyRespBizContent;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.service.AbsFactoryNotifyService;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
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
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;
import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;

/**
 * VIVO授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】JDJR授信结果通知")
public class JingdongCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {


    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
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
        logger.info("JDJR接收授信结果消息:{}", JSONObject.toJSON(request));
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
        JingdongCreditResultNotifyBo data = JingdongCreditResultNotifyBo.builder().build();
        data.setApplyNo(userApplyLog.getSerial());
        data.setMhtApplyNo(userApplyLog.getLawId());
        data.setCheckOpetator("SYSTEM");
        data.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        data.setCheckTime(DateUtil.convert2Str(userApplyLog.getCreatedAt(), DATE_TIME_FORMAT));
        if (StringUtils.isBlank(request.getResult())) {
            log.info("JDJR授信结果通知->API自有消息处理.uid:{} channel:{} ", uid, channel);
            //封装授信查询数据体
            data.setCheckStatus("FAILURE");
            data.setBizCode("INV00002");
            data.setBizMsg("其他原因异常");
            //////轮询最大次数 获取原因
            Object originalReq = HttpReqContextLocal.get().getRequest();
            if(originalReq instanceof RabbitMqProcessRequest) {
                RabbitMqProcessRequest orReq = (RabbitMqProcessRequest)originalReq ;
                String inmsg = (String)orReq.getMessageHeader().get("Inmsg");
                data.setBizMsg(inmsg);
            }
            //通知第三方
            JingdongResponseBody notifOut = commonService.egressPost(channel, "creditResultNotify", data, JingdongResponseBody.class);
            if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
                throw new ServiceException(new RuntimeException(notifOut.getSysInfo().getSysMsg()));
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
            logger.warn("JDJR授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
            return RabbitMqProcessResponse.builder().build();
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
        //封装授信查询数据体
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            data.setCheckStatus("SUCCESS");
            data.setCheckAmount(queryCreditResponse.getLimit());
            data.setExpiryTime(DateUtil.convert2Str(queryCreditResponse.getExpiryTime(), JingdongCommonConstant.DATE_TIME_FORMAT));
            //产品信息
            JingdongCreditResultNotifyBo.ProductInfo productInfo=JingdongCreditResultNotifyBo.ProductInfo.builder()
                    .productId("1917980058")
                    .supportPeriod(Joiner.on(",").join(queryCreditResponse.getLoanTerm()))
                    .interestRate(NumberUtil.yearRate2dayRate(queryCreditResponse.getLoanRate().get(0),6).toString())
                    .overdueInterestRate("0.000000")
                    .annualRate(String.format("%.6f",queryCreditResponse.getLoanRate().get(0)))
                    .interestsCalculation("MONTHLY_SAVINGS")
                    .repaymentMethod("EQUAL_PRINCIPAL_INTEREST")
                    .partialWithdraw("1")
                    .build();
            data.setProductInfo(productInfo);
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            data.setCheckStatus("PROCESSING");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            data.setCheckStatus("FAILURE");
            data.setBizCode("INV00001");
            data.setBizMsg(queryCreditResponse.getReasonMsg());
        }
        //通知第三方
        JingdongResponseBody notifOut = commonService.egressPost(channel, "creditResultNotify", data, JingdongResponseBody.class);
        if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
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
