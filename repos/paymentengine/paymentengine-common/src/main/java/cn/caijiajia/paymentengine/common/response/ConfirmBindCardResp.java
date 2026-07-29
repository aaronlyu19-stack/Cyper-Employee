package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @description: 确认绑卡返回
 * @author: wuqingwu
 * @create: 2021/11/25 16:19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmBindCardResp extends BaseResp implements ILogExtend {

    @ApiModelProperty("绑卡处理流水号")
    private String transSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum}
     */
    @ApiModelProperty("验证状态 参考 VerifyStatusEnum")
    private String verifyStatus;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    @ApiModelProperty("状态 参考 TransStatus")
    private String transStatus;

    @ApiModelProperty("卡id")
    private String cardId;

    @ApiModelProperty("渠道")
    private String transChannel;

    @ApiModelProperty("响应扩展域")
    private Map<String,Object> resExtInfo;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("transStatus",transStatus);
        map.put("verifyStatus",verifyStatus);
        map.put("transChannel",transChannel);
        return map;
    }
}
