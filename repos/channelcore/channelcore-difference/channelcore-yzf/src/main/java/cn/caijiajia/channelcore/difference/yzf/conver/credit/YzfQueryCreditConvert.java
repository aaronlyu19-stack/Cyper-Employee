package cn.caijiajia.channelcore.difference.yzf.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfQueryCreditRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfQueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "queryCredit")
public class YzfQueryCreditConvert extends YzfGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        YzfQueryCreditRequest yzfAccessRequest = JSONObject.parseObject(obj.toString(), YzfQueryCreditRequest.class);
        ValidateUtil.validate(yzfAccessRequest);
        HttpReqContextLocal.getArgs().put("yzfAccessRequest",yzfAccessRequest);
        String channel= HttpReqContextLocal.getChannel();
        UserApply ua =userApplyWrapMapper.getUserApplyBySerial(yzfAccessRequest.getApplyNo(),channel);
        if(null==ua){
            UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(yzfAccessRequest.getApplyNo(),channel);
            if(null==userApplyLog){
                logger.warn("TCJR授信查询id:{}不存在..",yzfAccessRequest.getApplyNo());
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("TCJR进件处理中的授信 id:{}..",yzfAccessRequest.getApplyNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);

        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(yzfAccessRequest.getUserId());
        qcr.setApplyNo(yzfAccessRequest.getApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        YzfQueryCreditResponse response = new YzfQueryCreditResponse();
        response.setResult(queryCreditResponse.getResult());
        response.setReasonCode(queryCreditResponse.getReasonCode());
        response.setReasonMsg(queryCreditResponse.getReasonMsg());
        response.setUserId(queryCreditResponse.getUserId());
        response.setApplyNo(queryCreditResponse.getApplyNo());
        response.setMinAmount(queryCreditResponse.getMinAmount());
        response.setRangeAmount(queryCreditResponse.getRangeAmount());
        response.setLoanUnit(queryCreditResponse.getLoanUnit());
        response.setLoanTerm(queryCreditResponse.getLoanTerm());
        response.setAvailableAmount(queryCreditResponse.getMaxAmount());
        response.setLimitAmount(queryCreditResponse.getLimit());
        List<Float> loanRates=queryCreditResponse.getLoanRate();
        if(CollectionUtils.isNotEmpty(loanRates)){
            response.setLoanRate(loanRates.get(loanRates.size()-1));
        }
        response.setExpireTime(Objects.nonNull(queryCreditResponse.getExpiryTime())?queryCreditResponse.getExpiryTime().getTime():null);
        return response;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg="服务异常";
        YzfQueryCreditResponse response = new YzfQueryCreditResponse();
        YzfQueryCreditRequest yzfAccessRequest=(YzfQueryCreditRequest)HttpReqContextLocal.getArgs().get("yzfAccessRequest");
        response.setApplyNo(yzfAccessRequest.getApplyNo());
        response.setUserId(yzfAccessRequest.getUserId());
        response.setResult("U");
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())){
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    //S:授信成功 F:授信拒绝 P:授信中 U:未知
                    response.setResult("F");
                    response.setReasonCode(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode());
                    response.setReasonMsg(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getMsg());
                }else {
                    //授信中
                    response.setResult("P");
                }
                return response;
            }
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }
        response.setReasonCode(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode());
        response.setReasonMsg(errMsg);
        return response;
    }

}
