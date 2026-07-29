package cn.caijiajia.lendfacade.service.middleware.logmonitor.tradecommon.decorator;

import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.decorator.RespCodeConvertUtils;
import cn.caijiajia.lendfacade.common.constans.ErrorCode;
import cn.caijiajia.tradecommon.logmonitor.service.ILogDataDecorator;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author limingliang
 */
@Service("respCodeConvertLogDataDecoratorForLendFacade")
public class RespCodeConvertLogDataDecorator implements ILogDataDecorator, InitializingBean {

    private Map<String, String> respCodeMap = Maps.newHashMap();

    @Override
    public String decorateRespMsg(String bizKey, String respCode) {
        return respCodeMap.get(respCode);
    }

    @Override
    public void decorateLogMap(String bizKey, Map<String, Object> logMap) {
        if (MapUtils.isEmpty(logMap)) {
            return;
        }
        for (Map.Entry<String, Object> errorCodeEntry : logMap.entrySet()) {
            String msg = TradeUtils.nvl(errorCodeEntry.getValue(), "错误描述信息为空").toString();
            if (StringUtils.startsWith(msg, "风险阻断逻辑执行异常")) {
                logMap.put(errorCodeEntry.getKey(), "风险阻断逻辑执行异常");
                break;
            }
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        respCodeMap = RespCodeConvertUtils.convertRespCodeMap(ErrorCode.values());
    }
}
