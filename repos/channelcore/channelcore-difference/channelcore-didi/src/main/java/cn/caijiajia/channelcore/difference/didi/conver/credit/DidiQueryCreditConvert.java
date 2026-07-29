package cn.caijiajia.channelcore.difference.didi.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.PipelineTaskInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiQueryCreditRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiQueryCreditResponse;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "queryCredit")
public class DidiQueryCreditConvert extends DidiGroovyHttpConvertor {
    public static final String VALIDATE_TIME = "2099-01-01 00:00:00";
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiQueryCreditRequest didiAccessRequest = JSONObject.parseObject(obj.toString(), DidiQueryCreditRequest.class);
        ValidateUtil.validate(didiAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiAccessRequest.getApplicationId(), channel);
        //异步不存在记录查询pipeline
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(didiAccessRequest.getApplicationId(), channel);
            if (null == userApplyLog) {
                logger.warn("滴滴授信查询id:{}不存在..", didiAccessRequest.getApplicationId());
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog", userApplyLog);
            logger.warn("进件处理中的授信 id:{}..", didiAccessRequest.getApplicationId());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(didiAccessRequest.getApplicationId());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        DidiQueryCreditResponse response = new DidiQueryCreditResponse();
        response.setCreditId(queryCreditResponse.getLawId());
        response.setApplicationId(queryCreditResponse.getApplyNo());
        DidiQueryCreditResponse.CreditBizInfo creditInfo = new DidiQueryCreditResponse.CreditBizInfo();
        response.setCreditInfo(creditInfo);
        response.setPartnerRcFeature("{\"partnerNewUser\":true}");
        //封装授信查询数据体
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
            response.setRefusalReasons(Lists.newArrayList(DidiQueryCreditResponse.RefusalReason.builder().code("ZAR10").message("风控审核拒绝").build()));
        }
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String channel = HttpReqContextLocal.getChannel();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                UserApplyLog userApplyLog = (UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                DidiQueryCreditResponse response = new DidiQueryCreditResponse();
                response.setCreditId(userApplyLog.getLawId());
                response.setApplicationId(userApplyLog.getSerial());
                DidiQueryCreditResponse.CreditBizInfo creditInfo = new DidiQueryCreditResponse.CreditBizInfo();
                response.setCreditInfo(creditInfo);
                response.setPartnerRcFeature("{\"partnerNewUser\":true}");
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    response.setCreditResult("2");
                    response.setRefusalReasons(Lists.newArrayList(DidiQueryCreditResponse.RefusalReason.builder().code(String.valueOf(RespDidiSysCode.CREDIT_APPLY_FAIL.getCode())).message(RespDidiSysCode.CREDIT_APPLY_FAIL.getMsg()).build()));
                    return response;
                } else {
                    //授信中
                    response.setCreditResult("3");
                }
                return response;
            }
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return DidiOutDTO.failure(null,RespDidiSysCode.CREDIT_QUERY_FAIL.getCode(),RespDidiSysCode.CREDIT_QUERY_FAIL.getMsg());
            }

        }

        return super.exceptionConvert(throwable);
    }
}