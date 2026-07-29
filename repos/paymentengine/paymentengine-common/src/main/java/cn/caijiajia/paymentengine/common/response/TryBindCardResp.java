package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/23 11:31
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryBindCardResp extends BaseResp implements ILogExtend {

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约受理流水号")
    private String transSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    @ApiModelProperty("状态 参考 TransStatus")
    private String transStatus;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum}
     */
    @ApiModelProperty("验证方式 参考 VerifyTypeEnum")
    private String verifyType;

    @ApiModelProperty("验证流水号")
    private String verifySerial;

    @ApiModelProperty("验证序列号")
    private String verifyToken;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum}
     */
    @ApiModelProperty("验证状态 参考 VerifyStatusEnum")
    private String verifyStatus;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransChannelEnum}
     */
    @ApiModelProperty("交易渠道 参考 TransChannelEnum")
    private String transChannel;

    @ApiModelProperty("扩展域")
    private Map<String,Object> resExtInfo;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("transStatus",transStatus);
        map.put("transChannel",transChannel);
        return map;
    }
}
