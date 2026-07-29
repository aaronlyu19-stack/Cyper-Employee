package cn.caijiajia.channelcore.difference.zhongan.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganQueryCreditRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganQueryCreditResponse;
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
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.math.BigDecimal;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "queryCredit")
public class ZhonganQueryCreditConvert extends ZhonganGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganQueryCreditRequest zhonganQueryCreditRequest = JSONObject.parseObject(obj.toString(), ZhonganQueryCreditRequest.class);
        ValidateUtil.validate(zhonganQueryCreditRequest);
        HttpReqContextLocal.getArgs().put("zhonganQueryCreditRequest",zhonganQueryCreditRequest);
        String channel= HttpReqContextLocal.getChannel();
        UserApply ua =userApplyWrapMapper.getUserApplyBySerial(zhonganQueryCreditRequest.getOuterCreditApplyNo(),channel);
        if(null==ua){
            UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(zhonganQueryCreditRequest.getOuterCreditApplyNo(),channel);
            if(null==userApplyLog){
                logger.warn("众安授信查询id:{}不存在..",zhonganQueryCreditRequest.getOuterCreditApplyNo());
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("众安进件处理中的授信 id:{}..",zhonganQueryCreditRequest.getOuterCreditApplyNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(zhonganQueryCreditRequest.getThirdUserNo());
        qcr.setApplyNo(zhonganQueryCreditRequest.getOuterCreditApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        ZhonganQueryCreditResponse response = new ZhonganQueryCreditResponse();
        response.setOuterCreditApplyNo(queryCreditResponse.getApplyNo());
        response.setStatus(this.getCreditStatus(queryCreditResponse.getResult()));
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(queryCreditResponse.getApplyNo(),ZhonganSystemConstant.RouteName_Code);
        String creditApplyTime= JsonPathBuildUtils.read(userApplyLog.getApplyInfo(),"channelParams.creditApplyTime","");
        response.setCreditApplyTime(creditApplyTime);
        if(RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())){
            response.setCreditAmount(NumberUtil.divide(queryCreditResponse.getLimit(),100));
            response.setAvailableAmount(NumberUtil.divide(queryCreditResponse.getMaxAmount(),100));
            response.setAmountInvalidDate(ZhonganSystemConstant.CREDIT_VALIDATE_TIME);
        }
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(response);
        return zhonganResponseBody;
    }

    private String getCreditStatus(String result){
        switch (result){
            case "S":
                return "3";
            case "P":
                return "1";
            case "F":
                return "2";
            default:
                return "1";
        }
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg="服务异常";
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        ZhonganQueryCreditResponse response = new ZhonganQueryCreditResponse();
        ZhonganQueryCreditRequest zhonganQueryCreditRequest=(ZhonganQueryCreditRequest)HttpReqContextLocal.getArgs().get("zhonganQueryCreditRequest");
        response.setOuterCreditApplyNo(zhonganQueryCreditRequest.getOuterCreditApplyNo());
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())){
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    //失败
                    response.setStatus("2");
                    response.setResultCode(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode());
                    response.setResultMsg(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getMsg());

//                    zhonganResponseBody.setRespCode("0014");
//                    zhonganResponseBody.setRespMsg(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getMsg());
                }else {
                    //授信中
                    response.setStatus("1");
                }
                zhonganResponseBody.setResult(response);
                return zhonganResponseBody;
            }
            if(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())){
                //失败
//                response.setStatus("2");
//                response.setResultCode(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode());
//                response.setResultMsg(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
                zhonganResponseBody.setRespCode("0402");
                zhonganResponseBody.setRespMsg(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
//                zhonganResponseBody.setResult(response);
                return zhonganResponseBody;
            }
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }

        zhonganResponseBody.setRespCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        zhonganResponseBody.setRespMsg(errMsg);

        return zhonganResponseBody;
    }

}
