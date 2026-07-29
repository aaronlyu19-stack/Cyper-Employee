package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmChangeHotBankCardRequest;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * 获取用户已绑银行卡列表参数转换
 *
 * @author wangtaotao
 */
@Slf4j
@Component
public class DxmChangeHotBankCardConvertor extends CommonConvertor {


    @Autowired
    private ParamHandleService paramHandleService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public String scene() {
        return "changeHotBankCard";
    }

    @Override
    public Request convertorToRequest(Object obj) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String requestBody = obj.toString();
        // 配置化参数转换
        DxmChangeHotBankCardRequest dxmChangeHotBankCardRequest = paramHandleService.requestConvert(requestBody, DxmChangeHotBankCardRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            dxmChangeHotBankCardRequest = (DxmChangeHotBankCardRequest) convertService.convertorToRequest(obj, dxmChangeHotBankCardRequest);
        }
        // 预借款模式
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, channel, dxmChangeHotBankCardRequest.getUserId());
        if (supportPreLendModel) {
            final boolean creditPass = creditQueryService.isCreditPass(dxmChangeHotBankCardRequest.getUserId(), channel);
            if (!creditPass) {
                dxmChangeHotBankCardRequest.setChangeHotCardWithoutUid(Indicator.Y);
            }
        }
        super.setBizRequest(dxmChangeHotBankCardRequest);
        return dxmChangeHotBankCardRequest;
    }

    @Override
    public Object convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamCheckException("DefaultResponseBody Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(defaultResponseBody);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto(defaultResponseBody, response, super.getBizRequest());
        }
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            return convertService.exceptionConvert(throwable, super.getBizRequest());
        }
        return super.exceptionConvert(throwable);
    }
}
