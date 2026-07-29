package cn.caijiajia.channelcore.difference.vivo.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoQueryCreditRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoQueryCreditResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.difference.vivo.util.VivoCreditUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;

@HttpHandlerConvertor(routeName = RouteName_Code, routeKey = "queryCredit")
public class VivoQueryCreditConvert extends VivoGroovyHttpConvertor {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;

    public static final String VALIDATE_TIME = "20990101 000000";
    @Override
    public Request convertorToRequest(Object obj) {
        VivoQueryCreditRequest vivoAccessRequest = JSONObject.parseObject(obj.toString(), VivoQueryCreditRequest.class);
        ValidateUtil.validate(vivoAccessRequest);
        String channel= RouteName_Code;
        String creditRefNo=vivoAccessRequest.getCreditRefNo();
        UserApply ua =userApplyWrapMapper.getUserApplyBySerial(creditRefNo,channel);
        if(null==ua){
            UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditRefNo,channel);
            if(null==userApplyLog){
                logger.warn("VIVO授信查询id:{}不存在..",creditRefNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("进件处理中的授信 id:{}..",creditRefNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }

        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(vivoAccessRequest.getOpenId());
        qcr.setApplyNo(vivoAccessRequest.getCreditRefNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        VivoResponseBody response = VivoResponseBody.builder().build();
        VivoQueryCreditResponse data = VivoQueryCreditResponse.builder().build();
        response.setData(data);
        //封装授信查询数据体
        data.setOpenId(queryCreditResponse.getUserId());   //  ua.getCuid()
        data.setCreditRefNo(queryCreditResponse.getApplyNo()); // ua.getSerial()
//        data.setPartnerCreditRefNo(queryCreditResponse.getApplyNo());   //ua.getSerial()
//        data.setPartnerOpenId(queryCreditResponse.getUserApplyPrimaryId()+""); //  ua.getId()
        data.setPartnerCreditRefNo(queryCreditResponse.getLawId());
        data.setPartnerOpenId(queryCreditResponse.getUserId());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("00");
            //用户信息
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            List<Float> loanDayRates = queryCreditResponse.getLoanDayRate();
            VivoQueryCreditResponse.LoanUserInfo loanUserInfo = new VivoQueryCreditResponse.LoanUserInfo();
            data.setLoanUserInfo(loanUserInfo);
            data.setPartnerBusinessTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            loanUserInfo.setMonthInterest(String.format("%.6f",loanDayRates.get(loanDayRates.size() - 1)));
            loanUserInfo.setYearInterest(String.format("%.6f",loanRates.get(loanRates.size() - 1)));
            loanUserInfo.setLimitType("1");
            loanUserInfo.setAccountStatus(2);
            VivoQueryCreditResponse.LimitInfo limitInfo = new VivoQueryCreditResponse.LimitInfo();
            loanUserInfo.setLimitInfo(limitInfo);
            limitInfo.setLimitStatus(VivoCreditUtil.getLimitStatus(queryCreditResponse.getExpiryTime()));
            if(AccountStatusEnum.BLOCKED.name().equals(queryCreditResponse.getAccountStatus())){
                limitInfo.setLimitStatus("3");
            }
            limitInfo.setTotalLimit(queryCreditResponse.getLimit());
            limitInfo.setRemainLimit(queryCreditResponse.getMaxAmount());
            limitInfo.setLimitType("1");
            limitInfo.setExpireDate(VivoCreditUtil.getCreditExpireDate(queryCreditResponse.getExpiryTime()));
            limitInfo.setUpdateDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("01");
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            data.setStatus("03");
            data.setPartnerBusinessTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            VivoQueryCreditResponse.RefuseDetail refuseDetail = VivoQueryCreditResponse.RefuseDetail.builder()
                    .refuseCode("14")
                    .refuseMsg("其他信息存在异常拒绝")
                    .ifReApply("0")
                    .ifRework("0")
                    .build();
            data.setRefuseDetail(refuseDetail);
        }
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO授信查询异常", throwable);
        VivoResponseBody response = VivoResponseBody.builder().build();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())){

                VivoQueryCreditResponse data = VivoQueryCreditResponse.builder().build();
                response.setData(data);
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                data.setOpenId(userApplyLog.getCuid());
                data.setCreditRefNo(userApplyLog.getSerial());
                data.setPartnerCreditRefNo(userApplyLog.getLawId());
                data.setPartnerOpenId(userApplyLog.getCuid());
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    data.setStatus("02");
                    VivoQueryCreditResponse.RefuseDetail refuseDetail = VivoQueryCreditResponse.RefuseDetail.builder()
                            .refuseCode("14")
                            .refuseMsg("其他信息存在异常拒绝")
                            .ifReApply("1")
                            .reApplyDate(DateUtil.convert2Str(DateUtil.getNewDate(),DateUtil.SIMPLE_DATE_TIME_FORMAT))    //可再次申请日期 ,参看ifReApply =1 时必传，ifReApply =0 时 不传
                            .ifRework("0")
                            .build();
                    data.setRefuseDetail(refuseDetail);
                }else {
                    //01：处理中
                    data.setStatus("01");
                }
                return response;
            }

            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
