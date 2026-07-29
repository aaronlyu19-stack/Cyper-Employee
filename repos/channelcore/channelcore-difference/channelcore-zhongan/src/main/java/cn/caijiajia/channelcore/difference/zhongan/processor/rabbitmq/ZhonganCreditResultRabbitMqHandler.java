package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.applycenter.common.bo.AuditResultResp;
import cn.caijiajia.applycenter.common.constant.AuditResultEnum;
import cn.caijiajia.applycenter.common.constant.FundTagEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganCreditResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 翼支付授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】众安授信结果通知")
public class ZhonganCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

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
    @Resource
    ApplyCenterFeignClient applyCenterFeignClient;
    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("众安接收授信结果消息:{}", JSON.toJSONString(request));

        if(configsUtil.ignoreHandle(request.getUid())){
            logger.info("raisecredit 授信消息忽略处理,uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }

        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (null == channelParam) {
            log.warn("授信结果通知->非api渠道:{}..", channel);
            return RabbitMqProcessResponse.builder().build();
        }

        String uid = request.getUid();
        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid,channel);
        if(null==userApplyLog){
            return RabbitMqProcessResponse.builder().build();
        }

        String lawId = request.getLawId();
        AuditResultResp auditResultResp = applyCenterFeignClient.queryFundList(uid, lawId, FundTagEnum.API_TAG.name());
        //有轻资产状态 终止。
        if (auditResultResp != null && !AuditResultEnum.NOT_FUND.name().equals(auditResultResp.getStatus())) {
            log.warn("重转轻 轻资产 终止 uid:{} lawId:{}",uid,lawId);
            return RabbitMqProcessResponse.builder().build();
        }
        //未查询到用户审核状态 继续走审核流程
        String creditApplyTime= JsonPathBuildUtils.read(userApplyLog.getApplyInfo(),"channelParams.creditApplyTime","");
        ZhonganCreditResultNotifyBo notifyBo = ZhonganCreditResultNotifyBo.builder().build();
        notifyBo.setProductCode("HB");
        notifyBo.setThirdUserNo(userApplyLog.getCuid());
        notifyBo.setCreditApplyNo(userApplyLog.getSerial());
        notifyBo.setCreditApplyTime(creditApplyTime);
        notifyBo.setChannelNo("DL-ZAXD001");
        if (StringUtils.isBlank(request.getResult())) {
            log.info("众安授信结果通知->API自有消息处理.uid:{} channel:{} ",uid,channel);
            notifyBo.setStatus("2");
            //////轮询最大次数 获取原因
            Object originalReq = HttpReqContextLocal.get().getRequest();
            if(originalReq instanceof RabbitMqProcessRequest) {
            	RabbitMqProcessRequest orReq = (RabbitMqProcessRequest)originalReq ;
            	String inmsg = (String)orReq.getMessageHeader().get("Inmsg");
            	notifyBo.setResultMsg(inmsg);
            }
            //通知第三方
            commonService.egressPost(channel, "creditResultNotify", notifyBo, null);
            return RabbitMqProcessResponse.builder().build();
        }

        UserApply ua = creditQueryService.getUserApply(uid,channel);
        Assert.notNull(ua, "消息不合法,需要等待进件pipeline执行完成 uid:{} channel:{}", uid,channel);
        /////////////异步进件新加逻辑////////////////

        // 终态 不回调
        if(CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()) || CreditStatusEnum.DENIED.name().equals(ua.getStatus())){
            logger.info("众安接收授信结果无需处理");
            return RabbitMqProcessResponse.builder().build();
        }
        //修改授信结果
        try {
            creditResultService.updateCreditStatus(ua.getId(), request.getResult(), request.getUid(), channel);
        } catch (ServiceException e) {
            logger.warn("众安授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
            return RabbitMqProcessResponse.builder().build();
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);

        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
            //授信拒绝
            notifyBo.setStatus("2");
            notifyBo.setResultMsg(queryCreditResponse.getReasonMsg());
        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
            Map<String,Object> args=HttpReqContextLocal.getArgs();
            AccountsResp accountResp =(AccountsResp)args.get("account");
            //List<Float> loanRate=queryCreditResponse.getLoanRate();
            notifyBo.setStatus("3");
            notifyBo.setCreditAmount(accountResp==null? BigDecimal.valueOf(0.00): NumberUtil.divide(accountResp.getLimit(),100));
            notifyBo.setAvailableAmount(accountResp==null? BigDecimal.valueOf(0.00):NumberUtil.divide(accountResp.getLimit(),100));
            notifyBo.setQuotaInvalidDate(ZhonganSystemConstant.CREDIT_VALIDATE_TIME);
        }else{
            //授信中
            notifyBo.setStatus("1");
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
