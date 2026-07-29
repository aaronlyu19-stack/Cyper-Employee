package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Slf4j
@Service
public class DxmRepaySubmitConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private DxmRepayService dxmRepayService;
    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;

    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        String periodNos = dxmRepayService.getRepayPeriodNos(req, repaySubmitRequest.getThirdOrderNo(), SystemConstant.DXM_ROUTENAME);
        repaySubmitRequest.setPeriodNos(periodNos);
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(repaySubmitRequest.getUserId(), SystemConstant.DXM_ROUTENAME, repaySubmitRequest.getCardNo());
        PreconditionUtil.checkArgument(bindCard != null, () ->
                new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg()));
        repaySubmitRequest.setBankCode(bindCard.getBankCode());
        repaySubmitRequest.setMobile(bindCard.getMobile());
        repaySubmitRequest.setCertificateNo(bindCard.getIdNo());

        Long realRepaymentAmount = JSONPath.read(req.toString(), "$.data.bizMsg.realRepaymentAmount",Long.class);
        repaySubmitRequest.setRealRepaymentAmount(realRepaymentAmount);
        repaySubmitRequest.setExtInfo(JSON.toJSONString(repaySubmitRequest));
        return repaySubmitRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
        JSONPath.set(resp, "$.data.bizMsg.instRepayOrderId", repaySubmitRequest.getRepaymentId());
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;

        String errorCode = null;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        }
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30001;
        }
        if (ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode().equals(errorCode) ||
                ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30008;
        }
        if (ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode().equals(errorCode) ||
                ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30002;
        }
        if (ChannelBusinessErrorEnum.REPAY_TRIAL_ERROR_AMOUNT_REPAY_LESS_TRIAL.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30003;
        }
        //还款交易中状态转换
        resCode = super.convertPayingStatus(resCode,errorMessage);
        if (ChannelBusinessErrorEnum.REPEAT_REPAY.getCode().equals(errorCode) ||
                ChannelBusinessErrorEnum.REPAY_STATUS_ERROR.getCode().equals(errorCode)) {
            if(Objects.nonNull(repaySubmitRequest)){
                RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaySubmitRequest.getRepaymentId(), SystemConstant.DXM_ROUTENAME);
                if(Objects.nonNull(repayOrder)){
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("instRepayOrderId",repaySubmitRequest.getRepaymentId());
                    return success(jsonObject);
                }
            }
            resCode = DxmResCode.F30004;
        }
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }


    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
