package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
@Slf4j
public class DxmLendSubmitConvertServiceImpl extends DxmBaseConvertService implements IConvertService {
    @Autowired
    private ILendBasicService lendBasicService;

    @Autowired
    private DxmCreditApplyFieldHandleServiceImpl dxmCreditApplyFieldHandleService;

    @Override
    public String scene() {
        return RouteKey.LEND_SUBMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) requestBody;
        // 参数校验补充
        checkAndSetParam(req, lendSubmitRequest);
        lendSubmitRequest.setOriginRequest(req.toString());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("sessionId", JSONPath.read(req.toString(), "$.data.bizMsg.sessionId"));
        lendSubmitRequest.setExtInfo(jsonObject.toJSONString());
        return lendSubmitRequest;
    }

    private void checkAndSetParam(Object req, LendSubmitRequest lendSubmitRequest) {
        String string = req.toString();
        String careerType = JSONPath.read(string, "$.data.bizMsg.expanding.careerType", String.class);
        String userHighestEducation = JSONPath.read(string, "$.data.bizMsg.expanding.userHighestEducation", String.class);
        String userMarriageStatus = JSONPath.read(string, "$.data.bizMsg.expanding.userMarriageStatus", String.class);
        log.info("userId[{}], careerType[{}], userHighestEducation[{}], userMarriageStatus[{}]", lendSubmitRequest.getUserId(), careerType, userHighestEducation, userMarriageStatus);
        // 非空校验
        checkParam(careerType, userHighestEducation, userMarriageStatus);
        CreditApplyFieldHandleVo creditApplyFieldHandleVo = CreditApplyFieldHandleVo.builder()
                .workType(careerType)
                .education(userHighestEducation)
                .marriage(userMarriageStatus).build();


        // 转换
        String workType = dxmCreditApplyFieldHandleService.workTypeConvert(creditApplyFieldHandleVo);
        String academic = dxmCreditApplyFieldHandleService.educationConvert(creditApplyFieldHandleVo);
        String marriage = dxmCreditApplyFieldHandleService.marriageConvert(creditApplyFieldHandleVo);
        log.info("userId[{}], workType[{}], academic[{}], marriage[{}]", lendSubmitRequest.getUserId(),workType, academic, marriage);
        // 保存信息
        Map<String, Object> extendInfo = Optional.ofNullable(lendSubmitRequest.getExtendInfo()).orElse(new HashMap<>());
        extendInfo.put(ChannelParamConstants.WORK_TYPE, workType);
        extendInfo.put(ChannelParamConstants.ACADEMIC, academic);
        extendInfo.put(ChannelParamConstants.MARRIAGE, marriage);
        lendSubmitRequest.setExtendInfo(extendInfo);

        //权益字段相关处理补充--度小满权益对接
        String primeOrderId = JSONPath.read(string, "$.data.bizMsg.expanding.primeOrderId", String.class);
        String usePrime = JSONPath.read(string, "$.data.bizMsg.expanding.usePrime", String.class);
        //权益订单号
        lendSubmitRequest.setChannelEquityOrderNo(primeOrderId);
        //是否支持权益
        lendSubmitRequest.setChooseEquityLend(StringUtils.isNotBlank(usePrime) && ChannelParamConstants.USE_EQUITY.equals(usePrime) ? Indicator.Y : Indicator.N);

    }

    private void checkParam(String careerType, String userHighestEducation, String userMarriageStatus) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(careerType), () -> new ParamCheckException("careerType is empty"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userHighestEducation), () -> new ParamCheckException("userHighestEducation is empty"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userMarriageStatus), () -> new ParamCheckException("userMarriageStatus is empty"));
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return super.success(null);
        }
        return super.error(DxmResCode.WRONG_ERROR, responseBody.getReasonMsg());
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        if (Objects.nonNull(lendSubmitRequest)) {
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendSubmitRequest.getThirdOrderNo(), SystemConstant.DXM_ROUTENAME);
            if (Objects.nonNull(lendOrder)) {
                if (LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())) {
                    return super.error(DxmResCode.ARG_ERROR, lendOrder.getMessage());
                }
                return super.success(null);
            }
        }
        String errorCode = "";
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
        if (ChannelBusinessErrorEnum.REPEAT_ORDER.getCode().equals(errorCode)) {
            return success(null);
        }
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (ChannelBusinessErrorEnum.LIMIT_LESS.getCode().equals(errorCode)) {
            resCode = DxmResCode.F21003;
        }
        if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(errorCode)) {
            resCode = DxmResCode.F21002;
        }
        if (ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode().equals(errorCode)) {
            resCode = DxmResCode.F21005;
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
