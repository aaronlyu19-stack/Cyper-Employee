package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/02 14:44
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OneClickBindCardApplyResp extends BaseResp implements ILogExtend {

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约受理流水号")
    private String transSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    @ApiModelProperty("状态 参考 TransStatus")
    private String transStatus;

    @ApiModelProperty("发卡银行地址")
    private String bankUrl;

    @ApiModelProperty("发卡银行请求参数")
    private String bankParams;

    @ApiModelProperty("扩展信息")
    private Map<String,Object> resExtInfo;


    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("transStatus",transStatus);
        return map;
    }
}
