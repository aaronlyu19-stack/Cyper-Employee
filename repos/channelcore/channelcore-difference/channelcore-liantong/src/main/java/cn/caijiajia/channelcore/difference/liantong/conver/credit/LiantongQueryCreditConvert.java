package cn.caijiajia.channelcore.difference.liantong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.PipelineTaskInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongQueryCreditRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongQueryCreditResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "queryCredit")
public class LiantongQueryCreditConvert extends LiantongGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    public static final String VALIDATE_TIME = "20990101";

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongQueryCreditRequest liantongAccessRequest = JSONObject.parseObject(obj.toString(), LiantongQueryCreditRequest.class);
        ValidateUtil.validate(liantongAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(liantongAccessRequest.getCreditNo(), channel);
        //异步不存在记录查询pipeline
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(liantongAccessRequest.getCreditNo(), channel);
            if (null == userApplyLog) {
                logger.warn("联通授信查询id:{}不存在..", liantongAccessRequest.getCreditNo());
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("进件处理中的授信 id:{}..", liantongAccessRequest.getCreditNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(liantongAccessRequest.getCreditNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        LiantongQueryCreditResponse response = LiantongQueryCreditResponse.builder().build();
        //封装授信查询数据体
        response.setHzfCreditNo(queryCreditResponse.getLawId());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            response.setStatus("S");
            response.setCreditTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
            //用户额度信息
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            LiantongQueryCreditResponse.UserLimitInfo userLimitInfo = new LiantongQueryCreditResponse.UserLimitInfo();
            response.setUserLimitInfo(userLimitInfo);
            userLimitInfo.setCreditAmount(queryCreditResponse.getLimit());
            userLimitInfo.setUsedAmount(queryCreditResponse.getLimit() - queryCreditResponse.getMaxAmount());
            userLimitInfo.setAvailableAmount(queryCreditResponse.getMaxAmount());
            userLimitInfo.setStartLoanAmount(queryCreditResponse.getMinAmount());
            userLimitInfo.setFrozenAmount(0);
            userLimitInfo.setEffectiveDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SECOND_DATE_FORMAT));
            userLimitInfo.setExpireDate(VALIDATE_TIME);
            userLimitInfo.setInterestRate(String.format("%.4f", loanRates.get(loanRates.size() - 1)));
            userLimitInfo.setInterestType("1");
            userLimitInfo.setHzfCreditNo(queryCreditResponse.getLawId());
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            //授信中
            response.setStatus("M");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            response.setStatus("F");
            response.setResultCode(queryCreditResponse.getReasonCode());
            response.setResultMsg("授信失败");
            response.setCreditTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        }
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String channel = HttpReqContextLocal.getChannel();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                LiantongQueryCreditResponse response = new LiantongQueryCreditResponse();
                response.setHzfCreditNo(userApplyLog.getLawId());
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    response.setStatus("F");
                    response.setResultCode(RespLiantongSysCode.FAIL.getCode());
                    response.setResultMsg("提交风控失败");
                    response.setCreditTime(DateUtil.convert2Str(userApplyLog.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
                } else {
                    //授信中
                    response.setStatus("M");
                }
                return response;
            }

        }
        return super.exceptionConvert(throwable);
    }
}
