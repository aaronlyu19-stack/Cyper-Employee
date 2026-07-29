package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmTradeSmsVerifyConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS_VERIFY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;
        final String openId = signingCardRequest.getUserId();
        final String channel = ParameterThreadLocal.getRequestChannel();

        Vcode vcode = vcodeService.getLastVcode(signingCardRequest.getRequestNo(),VcodeTemplateEnum.BIND_DEBIT.name(),channel);
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamCheckException("serialNo非法"));

        BindCard bindCard = bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("serialNo非法"));

        signingCardRequest.setRequestNo(bindCard.getSerial());
        signingCardRequest.setUserId(openId);
        signingCardRequest.setCardNo(bindCard.getBankCardNo());
        signingCardRequest.setSeqNo(vcode.getSeqNo());

        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
           return super.error(DxmResCode.F10007,responseBody.getReasonMsg());
        }
        return super.success(null);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.VCODE_EXPIRE.getCode().equals(errorCode)) {
                resCode = DxmResCode.F10008;
            }
        }
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode,errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
