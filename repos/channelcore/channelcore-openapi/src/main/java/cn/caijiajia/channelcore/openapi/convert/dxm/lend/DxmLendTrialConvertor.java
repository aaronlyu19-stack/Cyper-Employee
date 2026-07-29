package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmLendTrialResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Component
public class DxmLendTrialConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private Configs configs;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public String scene() {
        return "dxmLendTrial";
    }

    @Override
    protected Request convertorToRequest(Object req) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        // 配置化参数转换
        LendTrialRequest lendTrialRequest = paramHandleService.requestConvert(req.toString(), LendTrialRequest.class);
        if (StringUtils.isBlank(lendTrialRequest.getRequestNo())) {
            lendTrialRequest.setRequestNo(UuidUtil.uuid());
        }
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            lendTrialRequest = (LendTrialRequest) convertService.convertorToRequest(req, lendTrialRequest);
        }
        // 预借款模式
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, channel, lendTrialRequest.getUserId());
        if (supportPreLendModel) {
            final boolean creditPass = creditQueryService.isCreditPass(lendTrialRequest.getUserId(), channel);
            if (!creditPass) {
                lendTrialRequest.setLendTrialWithoutUid(Indicator.Y);
                lendTrialRequest.setApiBusinessTypeEnum(ApiBusinessTypeEnum.API_ASSET);
                // 获取试算年化利率,未配置默认0.3599
                final Map<String, String> preLendAnnualFeeRateConfig = configs.getPreLendAnnualFeeRateConfig();
                final BigDecimal annualFeeRate = Optional.ofNullable(preLendAnnualFeeRateConfig).map(it -> it.get(channel)).map(BigDecimal::new).orElse(new BigDecimal("0.3599"));
                lendTrialRequest.setAnnualFeeRate(annualFeeRate);
            }
        }
        super.setBizRequest(lendTrialRequest);
        return lendTrialRequest;
    }

    @Override
    protected Object convertToDto(Object resp) {
        Object response = paramHandleService.responseConvert((DxmLendTrialResponse) resp);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto((DxmLendTrialResponse)resp,response, super.getBizRequest());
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
