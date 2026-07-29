package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditResultNotifyBo;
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
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant.RouteName_Code;

/**
 * 拍拍贷结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = RouteName_Code,routeKey = "channelcore.queue.auditResultMsg",describe = "【消息】拍拍贷授信结果通知")
public class PPdCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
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
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("拍拍贷接收授信结果消息:{}", JSONObject.toJSONString(request));
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if ( null == channelParam ) {
            log.warn("拍拍贷授信结果通知->非api渠道:{}..",channel);
            return RabbitMqProcessResponse.builder().build();
        }
        RabbitMqProcessRequest rmqPreq = (RabbitMqProcessRequest)HttpReqContextLocal.get().getRequest();
        PPdCreditResultNotifyBo notifyBo = new PPdCreditResultNotifyBo();
        String uid = request.getUid();
        if (StringUtils.isBlank(request.getResult())) {
        	log.info("拍拍贷授信结果通知->API自有消息处理.uid:{} channel:{} ",uid,channel);
            notifyBo.setOrderNo(request.getSerial());
            //	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            notifyBo.setCreditStatus(4);
            notifyBo.setRejectReason((String)rmqPreq.getMessageHeader().get(RabbitMqProcessRequest.MSG_HED_INMSG_KEY));
            //通知第三方
            PPdNotifOutDTO outDto = commonService.egressPost(channel, "creditResultNotify", notifyBo, PPdNotifOutDTO.class);
            if (outDto.getCode() != 200) {
                logger.warn("授信结果通知拍拍贷返回结果非成功,授信id:{}code:{},msg:{}",request.getLawId(),outDto.getCode(),outDto.getMsg());
                throw new ServiceException(new RuntimeException(outDto.getMsg()));
            }
            return RabbitMqProcessResponse.builder().build();
        }
        
        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid,channel);
        if(null==userApplyLog){
            return RabbitMqProcessResponse.builder().build();
        }
        UserApply ua = creditQueryService.getUserApply(uid,channel);
        Assert.notNull(ua, "消息不合法,需要等待进件pipeline执行完成 uid:{} channel:{}", uid,channel);

        // 终态 不回调
        if(CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()) || CreditStatusEnum.DENIED.name().equals(ua.getStatus())){
            logger.info("拍拍贷接收授信结果无需处理");
            return RabbitMqProcessResponse.builder().build();
        }
        /////////////异步进件新加逻辑////////////////
        //修改授信结果
        try {
            creditResultService.updateCreditStatus(ua.getId(),request.getResult(),request.getUid(),channel);
        } catch (ServiceException e) {
            logger.warn("授信通过,开户失败.channel={},uid={}",channel,request.getUid(),e);
            return RabbitMqProcessResponse.builder().build();
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse =creditQueryService.creditQuery(ua.getUid(),channel);

        notifyBo.setOrderNo(queryCreditResponse.getApplyNo());//	订单编号	string	否

        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
            //授信拒绝
            notifyBo.setCreditStatus(1);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            notifyBo.setCreditTime(queryCreditResponse.getApprovalTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
//            notifyBo.setCanApplyTime(CANN_APPLY_TIME);//	可再次进件申请时间	timestamp	是	credit_status = 3,4时必传，时间戳，秒；
            notifyBo.setRejectReason("审核不通过");//授信拒绝原因	string	是	credit_status=1时，必传

        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
            notifyBo.setCreditStatus(2);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            //授信成功
            Map<String,Object> args= HttpReqContextLocal.getArgs();
            AccountsResp accountResp =(AccountsResp)args.get("account");
            notifyBo.setCreditTime(queryCreditResponse.getApprovalTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
            notifyBo.setTotalAmount(accountResp==null?0:accountResp.getLimit());//	授信总额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            notifyBo.setAvailableAmount(queryCreditResponse.getMaxAmount());//	最大可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            notifyBo.setMinAvailableAmount(queryCreditResponse.getMinAmount());//	最小可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            List<Integer> loanTerm=queryCreditResponse.getLoanTerm();
            if(CollectionUtils.isNotEmpty(loanTerm)){
                notifyBo.setLoanTermOption(JSONObject.toJSONString(loanTerm));//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
                notifyBo.setHighestPeriod(NumberUtil.max(loanTerm));//	最高可选期数	int	是	credit_status=2时，必传
            }
        }else{
            //授信中
            notifyBo.setCreditStatus(0);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
        }
        //通知第三方
        PPdNotifOutDTO outDto =commonService.egressPost(channel, "creditResultNotify", notifyBo, PPdNotifOutDTO.class);
        if (outDto.getCode() != 200) {
            logger.warn("授信结果通知拍拍贷返回结果非成功,授信id:{}code:{},msg:{}",request.getLawId(),outDto.getCode(),outDto.getMsg());
            throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
        return RabbitMqProcessResponse.builder().build();
    }


    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
