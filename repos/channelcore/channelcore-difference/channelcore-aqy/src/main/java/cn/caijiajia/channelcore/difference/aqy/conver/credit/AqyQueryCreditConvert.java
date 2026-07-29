package cn.caijiajia.channelcore.difference.aqy.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit.AqyQueryCreditRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit.AqyQueryCreditResponse;
import cn.caijiajia.channelcore.difference.aqy.mapstruct.AqyExtendInfoReqMapping;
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
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.dict.DictPoxy;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 查询授信审核结果-参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "queryCredit")
public class AqyQueryCreditConvert extends AqyGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private DictPoxy dictPoxy;

    @Override
    public Request convertorToRequest(Object obj) {
        AqyQueryCreditRequest aqyQueryCreditRequest = JSONObject.parseObject(obj.toString(), AqyQueryCreditRequest.class);
        ValidateUtil.validate(aqyQueryCreditRequest);
        HttpReqContextLocal.getArgs().put("aqyQueryCreditRequest", aqyQueryCreditRequest);
        String channel = SystemConstant.AQY_ROUTENAME;
        String applyNo = aqyQueryCreditRequest.getApplyNo();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, channel);
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
            if (null == userApplyLog) {
                logger.warn("AQY授信查询id:{}不存在..", applyNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog", userApplyLog);
            logger.warn("AQY进件处理中的授信 id:{}..", applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);

        }
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(aqyQueryCreditRequest.getUserId());
        qcr.setApplyNo(applyNo);
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        AqyQueryCreditResponse response = new AqyQueryCreditResponse();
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
            // 费率信息列表
            boolean exists = HttpReqContextLocal.getArgs().containsKey("userApiAccountOutBo");
            if (exists) {
                UserApiAccountOutBo userApiAccountOutBo = (UserApiAccountOutBo) HttpReqContextLocal.getArgs().get("userApiAccountOutBo");
                final List<FeeRateOutBo> aclFeeRates = userApiAccountOutBo.getAclFeeRates();
                if (CollectionUtils.isNotEmpty(aclFeeRates)) {
                    // 过滤期数
                    List<AqyFeeRateInfo> aqyFeeRateInfos = aclFeeRates.stream()
                            .filter(v -> CollectionUtils.isNotEmpty(queryCreditResponse.getLoanTerm())
                                    && queryCreditResponse.getLoanTerm().contains(v.getStage()))
                            .map(AqyExtendInfoReqMapping.INSTANCE::convertAqyFeeRateInfo)
                            .collect(Collectors.toList());
                    response.setFeeRateInfoList(aqyFeeRateInfos);
                }
            }
        }
        return response;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg = ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg();
        AqyQueryCreditResponse response = new AqyQueryCreditResponse();
        AqyQueryCreditRequest aqyQueryCreditRequest = (AqyQueryCreditRequest) HttpReqContextLocal.getArgs().get("aqyQueryCreditRequest");
        response.setApplyNo(aqyQueryCreditRequest.getApplyNo());
        response.setUserId(aqyQueryCreditRequest.getUserId());
        response.setResult(RespChannelCoreCode.STATUS_U.getCode());
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                UserApplyLog userApplyLog = (UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())) {
                    //S:授信成功 F:授信拒绝 P:授信中 U:未知
                    response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    // 从字典获取异常话术
                    String dictErrorMsg = dictPoxy.getDictErrorMsg(CommonConsts.API_CREDIT_QUERY_CODE, userApplyLog.getChannel(), ChannelBusinessErrorEnum.CREDIT_INFO_MISS);
                    response.setReasonCode(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode());
                    response.setReasonMsg(dictErrorMsg);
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
