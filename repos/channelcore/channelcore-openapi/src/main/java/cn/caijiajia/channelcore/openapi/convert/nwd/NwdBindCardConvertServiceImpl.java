package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdConstants;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBindCardResponse;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;


/**
 * <pre>
 * 你我贷绑卡
 * </pre>
 *
 * @author wangtaotao
 */
@Service("nwdBindCardConvertServiceImpl")
public class NwdBindCardConvertServiceImpl extends NwdBaseConvertService<NwdBindCardResponse> implements IConvertService {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String scene() {
        return RouteKey.BIND_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        // 银行映射
        final String bankCode = JSONPath.read(req.toString(), NwdConstants.BIND_CARD_REQUEST_PATH_CODE, String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(bankCode), () -> new ParamCheckException("code不能为空"));

        Pair<String, String> bankCodePair = getBankCodeName(bankCode);
        if (bankCodePair != null) {
            bindCardRequest.setBankNo(bankCodePair.getKey());
            bindCardRequest.setBankName(bankCodePair.getValue());
        }

        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(bindCardRequest.getApplyNo(),channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));

        bindCardRequest.setUserId(userApply.getCuid());
        bindCardRequest.setCardType(CardTypeEnum.DEBIT.name());
        return bindCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
    
    private Pair<String, String> getBankCodeName(String bankCode){
        final JSONObject channelParam = configsUtil.getChannelParam(SystemConstant.NWD_ROUTENAME);
        final JSONObject bankCodeConvertMap = Optional.ofNullable(channelParam.getJSONObject(NwdConstants.CONFIG_BANK_MAP)).orElse(new JSONObject());
        Pair<String, String> bankCodePair = null;
        for (Map.Entry<String, Object> entry : bankCodeConvertMap.entrySet()) {
            final String apiBankCode = entry.getKey();
            final JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(entry.getValue()));
            final String code = jsonObject.getString(NwdConstants.CONFIG_BANK_CODE);
            if (bankCode.equals(code)) {
                final String bankName = jsonObject.getString(NwdConstants.CONFIG_BANK_NAME);
                bankCodePair = Pair.of(apiBankCode, bankName);
            }
        }
        return bankCodePair;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        String errorMessage = super.exceptionMsgConvert(throwable, NwdSigningCardStatus.BIND_CARD_ERROR.getMsg());
        if (StringUtils.isNotBlank(errorMessage)) {
            return super.success(NwdBindCardResponse.builder()
                    .status(NwdSigningCardStatus.BIND_CARD_ERROR.getCode())
                    .desc(errorMessage)
                    .build());
        }
        return null;
    }
}
