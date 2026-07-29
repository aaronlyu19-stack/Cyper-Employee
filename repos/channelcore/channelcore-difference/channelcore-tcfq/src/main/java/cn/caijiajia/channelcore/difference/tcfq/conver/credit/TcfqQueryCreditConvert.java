package cn.caijiajia.channelcore.difference.tcfq.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqQueryCreditRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqQueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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

@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "queryCredit")
public class TcfqQueryCreditConvert extends TcfqGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqQueryCreditRequest tcfqQueryCreditRequest = JSONObject.parseObject(obj.toString(), TcfqQueryCreditRequest.class);
        ValidateUtil.validate(tcfqQueryCreditRequest);
        HttpReqContextLocal.getArgs().put("tcfqQueryCreditRequest", tcfqQueryCreditRequest);
        String channel = SystemConstant.TCFQ_ROUTENAME;
        String applyNo = tcfqQueryCreditRequest.getApplyNo();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, channel);
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
            if (null == userApplyLog) {
                logger.warn("TCFQ授信查询id:{}不存在..", applyNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog", userApplyLog);
            logger.warn("TCFQ进件处理中的授信 id:{}..", applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);

        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(tcfqQueryCreditRequest.getUserId());
        qcr.setApplyNo(applyNo);
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        TcfqQueryCreditResponse response = new TcfqQueryCreditResponse();
        final String result = queryCreditResponse.getResult();
        response.setResult(queryCreditResponse.getResult());
        response.setReasonCode(queryCreditResponse.getReasonCode());
        response.setReasonMsg(queryCreditResponse.getReasonMsg());
        response.setUserId(queryCreditResponse.getUserId());
        response.setApplyNo(queryCreditResponse.getApplyNo());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            response.setMinAmount(queryCreditResponse.getMinAmount());
            response.setRangeAmount(queryCreditResponse.getRangeAmount());
            response.setLoanUnit(queryCreditResponse.getLoanUnit());
            response.setLoanTerm(queryCreditResponse.getLoanTerm());
            response.setAvailableAmount(queryCreditResponse.getMaxAmount());
            response.setLimitAmount(queryCreditResponse.getLimit());
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            if (CollectionUtils.isNotEmpty(loanRates)) {
                response.setLoanRate(loanRates.get(loanRates.size() - 1));
            }
            response.setApprovalTime(queryCreditResponse.getApprovalTime());
        }
        return response;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg = ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg();
        TcfqQueryCreditResponse response = new TcfqQueryCreditResponse();
        TcfqQueryCreditRequest tcfqQueryCreditRequest = (TcfqQueryCreditRequest) HttpReqContextLocal.getArgs().get("tcfqQueryCreditRequest");
        response.setApplyNo(tcfqQueryCreditRequest.getApplyNo());
        response.setUserId(tcfqQueryCreditRequest.getUserId());
        response.setResult(RespChannelCoreCode.STATUS_U.getCode());
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                UserApplyLog userApplyLog = (UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())) {
                    //S:授信成功 F:授信拒绝 P:授信中 U:未知
                    response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    response.setReasonCode(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode());
                    response.setReasonMsg(userApplyLog.getMessage());
                } else {
                    //授信中
                    response.setResult(RespChannelCoreCode.STATUS_P.getCode());
                }
                return response;
            }
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
        }
        response.setReasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        response.setReasonMsg(errMsg);
        return response;
    }

}
