package cn.caijiajia.payment.common.resp;

/**
 * @author LiLinZhi
 * @date 2018-04-12 下午3:30
 */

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
public class ContractValidationResp implements ILogExtend {

    /**
     * 验证状态
     */
    private ValidationResultStatus status;

    /**
     * 验证结果码(ValidationCodeEnum)
     */
    private String code;

    /**
     * 返回话术
     */
    private String message;

    /**
     * 是否发验证码,暂时是true
     */
    private Boolean sendVCode;

    /**
     * 验证流水号,预绑卡返回
     */
    private String transSerial;

    /**
     * 转换后payment自身code
     */
    private Integer hbCode;

    /**
     * 渠道方返回原始message
     */
    private String thirdPartyMessage;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("status", status);
        logExtendParams.put("code", code);
        logExtendParams.put("hbCode", hbCode);
        logExtendParams.put("message", message);
        logExtendParams.put("thirdPartyMessage", thirdPartyMessage);

        return logExtendParams;
    }
}
