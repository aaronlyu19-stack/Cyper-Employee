package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.util.Map;

/**
 * @author limingliang
 */
@Data
@ApiModel("借款方案获取V2请求")
public class LendMatchV2Req extends LendBaseReq implements ILogExtend {

    @NotBlank(message = "bizSerial流水号不能为空")
    @ApiModelProperty(value = "业务唯一流水号")
    private String bizSerial;

    /**
     * 参考枚举 {@link cn.caijiajia.lendengine.common.constant.AssetTypeEnum}
     */
    @NotBlank(message = "assetType资产类型不能为空")
    @ApiModelProperty(value = "资产类型")
    @Pattern(regexp = "HEAVY|LIGHT", message = "assetType不支持")
    private String assetType;

    /**
     * 参考 cn.caijiajia.lendengine.constant.LendTypeCode，没有可用的枚举
     */
    @NotBlank(message = "lendType借款类型不能为空")
    @ApiModelProperty(value = "借款类型，预借款或正式借款「LOAN、PRELOAN」")
    private String lendType;

    /**
     * 业务类型标签
     * 如果多个，使用英文「,」隔开
     * 接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND
     * 参考枚举 {@link cn.caijiajia.lendengine.common.constant.BizTypeTagCode}
     */
    @ApiModelProperty(value = "业务类型标签，" +
            "如果多个，使用英文「,」隔开" +
            "接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND")
    private String bizTypeTag;

    /**
     * todolml 需要确认风控是否需要该字段
     */
    @ApiModelProperty(value = "扩展信息")
    private Map<String, Object> extendInfo;

    @ApiModelProperty(value = "接口版本，禁止外部使用")
    private String version;

    @ApiModelProperty(value = "资方bank,轻资产借款流程使用")
    private String bank;

    @ApiModelProperty(value = "资方assetId,轻资产借款流程使用")
    private String assetId;

    @ApiModelProperty(value = "扩展输入项")
    private Map<String, Object> extInputField;

    @ApiModelProperty(value = "是否支持轻资产预借款")
    private Boolean rejectLightPreLoan;

    @ApiModelProperty(value = "是否支持对客额度展示")
    private Boolean customerLimitSupport;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }
}
