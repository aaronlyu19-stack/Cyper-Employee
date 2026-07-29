package cn.caijiajia.channelcore.difference.yqg.service.card;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.card.SignCardStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgSignCardResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 洋钱罐绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgSignCardConvertServiceImpl implements IConvertService {

    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return YqgMethods.SIGNING_CARD_SYNC.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        // 验证码校验编号
        final Object codeVerifyNo = JSONPath.read(req.toString(), "$.data.code_verify_no");
        PreconditionUtil.checkArgument(codeVerifyNo != null, () -> new ParamCheckException("codeVerifyNo Illegal"));
        Vcode vcode = vcodeService.getLastVcode(codeVerifyNo.toString(), VcodeTemplateEnum.BIND_DEBIT.name(), channel);
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamCheckException("codeVerifyNo Illegal"));

        // 获取绑卡信息
        final String bindCardId = vcode.getBindCardId();
        final BindCard bindCard = bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(bindCardId));
        signingCardRequest.setRequestNo(bindCard.getSerial());
        signingCardRequest.setThirdOrderNo(bindCard.getThirdOrderNo());
        signingCardRequest.setRepaySerial(bindCard.getRepaySerial());
        return signingCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {

        final String reasonCode = responseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode().equals(reasonCode)) {
            return YqgSignCardResponse.builder()
                    .status(SignCardStatus.BIND_AGAIN.getCode())
                    .build();
        }

        if (!RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return YqgSignCardResponse.builder()
                    .status(SignCardStatus.FAILED.getCode())
                    .message(StringUtils.defaultIfBlank(responseBody.getReasonMsg(), "验证码校验失效"))
                    .build();
        }
        return YqgSignCardResponse.builder()
                .status(SignCardStatus.SUCCESS.getCode())
                .build();

    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
