package cn.caijiajia.payment.common.resp;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class WechatTransferResp implements ILogExtend {

    /**
     * 废弃中，后续使用 transResult 响应结果不返回枚举值
     */
    @Deprecated
    private TransResultStatus transResultStatus;

    /**
     * 交易结果
     * {@link cn.caijiajia.payment.common.constant.inner.TransResultStatus}
     */
    private String transResult;

    private String message;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("transResultStatus", transResultStatus);
        logExtendParams.put("message", message);

        return logExtendParams;
    }
}
