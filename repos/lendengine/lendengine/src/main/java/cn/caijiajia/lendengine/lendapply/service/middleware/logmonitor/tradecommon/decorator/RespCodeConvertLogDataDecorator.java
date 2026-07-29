package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.decorator;

import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.ExceptionMsgParser;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.decorator.RespCodeConvertUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogContext;
import cn.caijiajia.tradecommon.logmonitor.service.ILogDataDecorator;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author limingliang
 */
@Service
public class RespCodeConvertLogDataDecorator implements ILogDataDecorator, InitializingBean {


    private Map<String, String> respCodeMap = Maps.newHashMap();

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Override
    public String decorateRespMsg(String bizKey, String respCode) {
        String respMsg = respCodeMap.get(respCode);
        if (Objects.equals("500", respCode) && StringUtils.containsIgnoreCase(respMsg, "Http client call error:")) {
            respMsg = "外部服务异常";
        }
        return respMsg;
    }

    /**
     * 后于{@link #decorateRespMsg}
     *
     * @param bizKey
     * @param logMap
     * @param logContext
     */
    @Override
    public void decorateLogMap(String bizKey, Map<String, Object> logMap, LogContext logContext) {
        if (StringUtils.isNotEmpty((String) logMap.get("bank"))) {
            logMap.put("assetBank", logMap.get("bank"));
        }
        if (StringUtils.isEmpty((String) logMap.get("assetType")) && StringUtils.isNotEmpty((String) logMap.get("assetBank"))) {
            logMap.put("assetType", assetTypeByBank((String) logMap.get("assetBank")));
        }
        refreshRespForHttpClientException(logMap, logContext);
    }

    private void refreshRespForHttpClientException(Map<String, Object> logMap, LogContext logContext) {
        ExceptionMsgParser.parse(logContext.getEx())
                .map(RpcExceptionMsgBody::getParsedDesc)
                .filter(StringUtils::isNotBlank)
                .ifPresent(parsedDesc -> logMap.put("respMsg", specialHandleHttpClientExceptionRespMsg(parsedDesc)));
    }

    private String specialHandleHttpClientExceptionRespMsg(String respMsg) {
        //例：「RPC」loancore|tfdSetupWithdraw --- 没有匹配的子产品, 产品代码[CASH],还款方式[AI]+期数[12]+金额[10000000]+标签[null]
        if (StringUtils.contains(respMsg, "没有匹配的子产品")) {
            //匹配不到返回原描述
            respMsg = StringUtils.substringBefore(respMsg, ",还款方式[");
        }
        return respMsg;
    }


    public String assetTypeByBank(String bank) {
        AssetAttributeEnum assetAttributeEnumBy = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bank);
        switch (assetAttributeEnumBy) {
            case HEAVY_ASSET:
                return "HEAVY";
            case LIGNT_ASSET:
                return "LIGHT";
            case UNKNOWN:
                return "UNKNOWN";
            default:
                return null;
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        respCodeMap = RespCodeConvertUtils.convertRespCodeMap(ErrorRspCode.values());
    }
}
