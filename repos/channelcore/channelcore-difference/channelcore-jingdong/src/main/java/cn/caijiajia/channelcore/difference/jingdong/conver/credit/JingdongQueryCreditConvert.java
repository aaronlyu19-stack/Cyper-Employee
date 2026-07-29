package cn.caijiajia.channelcore.difference.jingdong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongQueryCreditRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongQueryCreditResponse;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;
import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

@HttpHandlerConvertor(routeName = RouteName_Code, routeKey = "queryCredit")
public class JingdongQueryCreditConvert extends JingdongGroovyHttpConvertor {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongQueryCreditRequest jingdongQueryCreditRequest = JSONObject.parseObject(obj.toString(), JingdongQueryCreditRequest.class);
        ValidateUtil.validate(jingdongQueryCreditRequest);
        String channel= RouteName_Code;
        String applyNo=jingdongQueryCreditRequest.getApplyNo();
        UserApply ua =userApplyWrapMapper.getUserApplyBySerial(applyNo,channel);
        HttpReqContextLocal.getArgs().put("userApply",ua);
        if(null==ua){
            UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo,channel);
            if(null==userApplyLog){
                logger.warn("JDJR授信查询id:{}不存在..",applyNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("JDJR进件处理中的授信 id:{}..",applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }

        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(jingdongQueryCreditRequest.getUserId());
        qcr.setApplyNo(jingdongQueryCreditRequest.getApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        JingdongQueryCreditResponse data = JingdongQueryCreditResponse.builder().build();
        UserApply ua=(UserApply) HttpReqContextLocal.getArgs().get("userApply");
        //封装授信查询数据体
        data.setMhtApplyNo(queryCreditResponse.getLawId());
        data.setApplyNo(queryCreditResponse.getApplyNo());
        data.setCheckTime(DateUtil.convert2Str(ua.getCreatedAt(), DATE_TIME_FORMAT));
        data.setCheckOpetator("SYSTEM");
        data.setBizCode("00000");
        data.setBizMsg("成功");
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            data.setCheckStatus("SUCCESS");
            data.setCheckAmount(queryCreditResponse.getLimit());
            data.setExpiryTime(DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DATE_TIME_FORMAT));
            //产品信息
            JingdongQueryCreditResponse.ProductInfo productInfo=JingdongQueryCreditResponse.ProductInfo.builder()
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
        return data;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("JDJR授信查询异常", throwable);
        JingdongQueryCreditResponse data = JingdongQueryCreditResponse.builder().build();
        data.setBizCode("INV00001");
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())){
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                data.setApplyNo(userApplyLog.getSerial());
                data.setMhtApplyNo(userApplyLog.getLawId());
                data.setCheckTime(DateUtil.convert2Str(userApplyLog.getCreatedAt(), DATE_TIME_FORMAT));
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    data.setBizCode("INV00002");
                    data.setCheckStatus("FAILURE");
                    data.setBizMsg("进件失败");
                }else {
                    data.setBizCode("00000");
                    data.setBizMsg("成功");
                    data.setCheckStatus("PROCESSING");
                }
            }else {
                data.setCheckStatus("FAILURE");
                data.setBizMsg("进件失败");
            }

        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            data.setCheckStatus("FAILURE");
            data.setBizMsg(se.getErrorMessage());
        } else {
            data.setCheckStatus("FAILURE");
            data.setBizMsg(throwable.getMessage());
        }
        return data;
    }

}
