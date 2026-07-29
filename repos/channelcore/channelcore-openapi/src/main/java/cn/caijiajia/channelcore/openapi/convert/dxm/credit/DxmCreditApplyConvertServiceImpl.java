package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * <pre>
 * 小赢快贷用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmCreditApplyConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }

    private static  final String DEFAULT_VALUE = "-9999";
    private static  final String UNKNOWN = "未知";

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
        if(Objects.nonNull(creditApplyRequest.getLbsInfoBO()) &&
                (DEFAULT_VALUE.equals(creditApplyRequest.getLbsInfoBO().getMeridian()) ||
                        DEFAULT_VALUE.equals(creditApplyRequest.getLbsInfoBO().getParallel()))){
            creditApplyRequest.getLbsInfoBO().setMeridian(null);
            creditApplyRequest.getLbsInfoBO().setParallel(null);
        }
        // 度小满单位名称&单位地址字段兜底映射
        if (creditApplyRequest.getUserBaseInfoBO() != null) {
            if (DEFAULT_VALUE.equals(creditApplyRequest.getUserBaseInfoBO().getCompanyName()) || StringUtils.isBlank(creditApplyRequest.getUserBaseInfoBO().getCompanyName())) {
                creditApplyRequest.getUserBaseInfoBO().setCompanyName(UNKNOWN);
            }
            if (DEFAULT_VALUE.equals(creditApplyRequest.getUserBaseInfoBO().getCompanyAddress()) || StringUtils.isBlank(creditApplyRequest.getUserBaseInfoBO().getCompanyAddress())) {
                creditApplyRequest.getUserBaseInfoBO().setCompanyAddress(UNKNOWN);
            }
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return super.success(null);
        }
        return super.error(DxmResCode.ACCOUNT_STATE_ERROR,responseBody.getReasonMsg());
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        if(Objects.nonNull(creditApplyRequest) && StringUtils.isNotBlank(creditApplyRequest.getApplyNo())){
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditApplyRequest.getApplyNo(), SystemConstant.DXM_ROUTENAME);
            if(Objects.nonNull(userApplyLog)){
                return super.success(null);
            }
        }
        String errorMessage = throwable.getMessage();
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        if (throwable instanceof BizException && ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(((BizException) throwable).getErrorCode())) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = ((BizException) throwable).getErrorMessage();
            return super.errorWithoutFormatMsg(resCode,errorMessage);
        }
        return super.error(resCode,errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
