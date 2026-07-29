package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:16
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ValidationResultResp implements ILogExtend {

    private ValidationResultStatus status;

    private Integer code;

    private String message;

    /**
     * 转换后payment自身code
     */
    private Integer hbCode;

    /**
     * 渠道方原始message
     */
    private String thirdPartyMessage;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParam = Maps.newHashMap();

        logExtendParam.put("status", status);
        logExtendParam.put("code", code);
        logExtendParam.put("hbCode", hbCode);
        logExtendParam.put("message", message);
        logExtendParam.put("thirdPartyMessage", thirdPartyMessage);

        return logExtendParam;
    }
}
