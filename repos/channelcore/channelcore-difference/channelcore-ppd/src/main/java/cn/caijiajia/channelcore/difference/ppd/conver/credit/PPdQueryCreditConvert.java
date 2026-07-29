package cn.caijiajia.channelcore.difference.ppd.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.PipelineTaskInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdQueryCreditRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdQueryCreditResponse;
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
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code,routeKey =  "queryCredit")
public class PPdQueryCreditConvert extends PPdGroovyHttpConvertor {


    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
//    static final long CANN_APPLY_TIME=new DateTime(2099,12,31,23,59).getMillis()/1000;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdQueryCreditRequest queryCreditRequest= JSONObject.parseObject(obj.toString(), PPdQueryCreditRequest.class);
        ValidateUtil.validate(queryCreditRequest);
        String channel=HttpReqContextLocal.getChannel();
        String orderNo=queryCreditRequest.getOrderNo();
        UserApply ua =userApplyWrapMapper.getUserApplyBySerial(orderNo,channel);
        if(null==ua){
            UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(orderNo,channel);
            if(null==userApplyLog){
                logger.warn("拍拍贷授信查询id:{}不存在..",orderNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("进件处理中的授信 id:{}..",orderNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);

        }
        QueryCreditRequest qcr=new QueryCreditRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(ua.getSerial());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse=(QueryCreditResponse)obj;

        PPdQueryCreditResponse response=new PPdQueryCreditResponse();
        response.setOrderNo(queryCreditResponse.getApplyNo());//	订单编号	string	否	/

        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
            //授信拒绝
            response.setCreditStatus(1);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            response.setCreditTime(queryCreditResponse.getApprovalTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
//            response.setCanApplyTime(CANN_APPLY_TIME);//	可再次进件申请时间	timestamp	是	credit_status = 3,4时必传，时间戳，秒；
            response.setRejectReason("审核不通过");//授信拒绝原因	string	是	credit_status=1时，必传

        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
            response.setCreditStatus(2);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            //授信成功
            Map<String,Object> args= HttpReqContextLocal.getArgs();
            AccountsResp accountResp =(AccountsResp)args.get("account");
            response.setCreditTime(queryCreditResponse.getApprovalTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
            response.setTotalAmount(accountResp.getLimit());//	授信总额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            response.setAvailableAmount(queryCreditResponse.getMaxAmount());//	最大可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            response.setMinAvailableAmount(queryCreditResponse.getMinAmount());//	最小可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
//            response.setLoanTermOption(JSONObject.toJSONString(queryCreditResponse.getLoanTerm()));//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
//            response.setHighestPeriod(NumberUtil.max(queryCreditResponse.getLoanTerm()));//	最高可选期数	int	是	credit_status=2时，必传
            List<Integer> loanTerm=queryCreditResponse.getLoanTerm();
            if(CollectionUtils.isNotEmpty(loanTerm)){
                response.setLoanTermOption(JSONObject.toJSONString(loanTerm));//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
                response.setHighestPeriod(NumberUtil.max(loanTerm));//	最高可选期数	int	是	credit_status=2时，必传
            }
        }else{
            //授信中
            response.setCreditStatus(0);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
        }

        return PPdOutDTO.success(response);
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg="服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())){
                UserApplyLog userApplyLog=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                PPdQueryCreditResponse response=new PPdQueryCreditResponse();
                response.setOrderNo(userApplyLog.getSerial());
                if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
                    //4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
                    response.setCreditStatus(4);
                }else {
                    //授信中
                    response.setCreditStatus(0);
                }
                return PPdOutDTO.success(response);
            }

            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }

        PPdOutDTO responseBody = PPdOutDTO.builder()
                .code(400)
                .msg(errMsg)
                .build();

        return responseBody;
    }
}
