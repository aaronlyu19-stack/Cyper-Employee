package cn.caijiajia.channelcore.difference.bairong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongQueryCreditRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongQueryCreditResponse;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "queryCredit")
public class BairongQueryCreditConvert extends BairongGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;

    @Autowired
    private BairongCreditQueryService bairongCreditQueryService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongQueryCreditRequest bairongAccessRequest = JSONObject.parseObject(obj.toString(), BairongQueryCreditRequest.class);
        ValidateUtil.validate(bairongAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(String.valueOf(bairongAccessRequest.getApplyId()), channel);
        //异步不存在记录查询pipeline
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(String.valueOf(bairongAccessRequest.getApplyId()), channel);
            if (null == userApplyLog) {
                logger.warn("百融授信查询id:{}不存在..", bairongAccessRequest.getApplyId());
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog",userApplyLog);
            logger.warn("进件处理中的授信 id:{}..", bairongAccessRequest.getApplyId());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(String.valueOf(bairongAccessRequest.getApplyId()));
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        BairongQueryCreditResponse response = new BairongQueryCreditResponse();
        //封装授信查询数据体
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            response.setStatus(6002);
            BairongQueryCreditResponse.AmountOption amountOption = new BairongQueryCreditResponse.AmountOption();
            amountOption.setMin(queryCreditResponse.getMinAmount() / 100);
            amountOption.setMax(queryCreditResponse.getMaxAmount() / 100);
            amountOption.setStep(queryCreditResponse.getRangeAmount());
            //支持的期数
            JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
            JSONArray jsonArray = channelParam.getJSONArray("stageList");
            //支持的期数
            List<Integer> stageList = jsonArray.toJavaList(Integer.class);
            amountOption.setPeriods(stageList);
            response.setAmountOption(Lists.newArrayList(amountOption));
            response.setTotalAmount(queryCreditResponse.getLimit());
            response.setSurplusAmount(queryCreditResponse.getMaxAmount());
            response.setYearRate(String.format("%.4f", queryCreditResponse.getLoanRate().get(0) * 100));
            response.setCreditEndTime(Optional.ofNullable(queryCreditResponse.getExpiryTime()).map(Date::getTime).orElse(null));
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            response.setStatus(6003);
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            response.setStatus(6004);
            response.setRejectReason(7);//7-风控拒绝
        }

        String uid = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER);
        response.setCreditUnfrozenTime(bairongCreditQueryService.blockExpireDate(uid));
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                UserApplyLog userApplyLog = (UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                BairongQueryCreditResponse response = new BairongQueryCreditResponse();
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())) {
                    response.setStatus(6004);
                    response.setRejectReason(7);//7-风控拒绝
                } else {
                    //授信中
                    response.setStatus(6003);
                }
                return response;
            }

        }
        return super.exceptionConvert(throwable);
    }
}