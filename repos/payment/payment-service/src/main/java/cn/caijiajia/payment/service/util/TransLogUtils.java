package cn.caijiajia.payment.service.util;

import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * @author liMingLiang
 * @date 2019/9/25
 */
@Slf4j
public class TransLogUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private TransLogUtils() {
    }

    public static ThirdPartyChannel realChannelOrNull(TransLog transLog) {
        return realChannel(transLog).orElseGet(() -> {
            PAY_LOG.error(null, LogPayLoad.of(ErrorRspCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getMsg(), transLog));
            return null;
        });
    }

    /**
     * cn.caijiajia.payment.common.constant.ExtendKeyCode
     */
    public static void putExtend(TransLog transLog, String key, String value) {
        JSONObject extend = fetchTransLogExtend(transLog);
        extend.put(key, value);
        transLog.setExtend(extend.toJSONString());
    }

    /**
     * cn.caijiajia.payment.common.constant.ExtendKeyCode
     */
    public static Optional<String> fetchStringOfExtend(TransLog transLog, String key) {
        JSONObject extend = fetchTransLogExtend(transLog);
        return Optional.ofNullable(extend.getString(key));
    }

    /**
     * cn.caijiajia.payment.common.constant.ExtendKeyCode
     */
    public static boolean fetchBooleanOfExtend(TransLog transLog, String key) {
        JSONObject extend = fetchTransLogExtend(transLog);
        return extend.getBooleanValue(key);
    }


    public static JSONObject fetchTransLogExtend(TransLog transLog) {
        JSONObject extend;
        if (StringUtils.isNotBlank(transLog.getExtend())) {
            extend = JSON.parseObject(transLog.getExtend());
        } else {
            extend = new JSONObject();
        }
        return extend;
    }

    public static Optional<ThirdPartyChannel> realChannel(TransLog transLog) {
        String extendStr = transLog.getExtend();
        return Optional.ofNullable(Stream.of(extendStr)
            .filter(StringUtils::isNotBlank)
            .map(JSON::parseObject)
            .filter(Objects::nonNull)
            .map(extend -> extend.getObject(ExtendKeyCode.REAL_CHANNEL, ThirdPartyChannel.class))
            .filter(Objects::nonNull)
            .findAny()
            .orElse(Enums.getIfPresent(ThirdPartyChannel.class, transLog.getThirdPartyChannel()).orNull()));
    }

}
