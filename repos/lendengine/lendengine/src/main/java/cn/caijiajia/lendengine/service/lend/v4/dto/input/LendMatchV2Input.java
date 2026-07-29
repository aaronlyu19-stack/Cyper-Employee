package cn.caijiajia.lendengine.service.lend.v4.dto.input;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author limingliang
 */
@Data
public class LendMatchV2Input {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    @NotBlank(message = "uid 不能为空")
    private String uid;
    /**
     * 业务类型
     */
    @NotNull(message = "bizType 不能为空")
    private BizTypeCode bizType;

    /**
     * 借款发起渠道
     */
    @NotNull(message = "lendSource 不能为空")
    private String lendSource;

    private String productCd;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @NotBlank(message = "bizSerial 流水号不能为空")
    private String bizSerial;

    @NotNull(message = "assetType 资产类型不能为空")
    private AssetTypeEnum assetType;

    @NotNull(message = "userAccType 资产类型不能为空")
    private UserAccTypeCode userAccType;

    @NotNull(message = "lendType 借款类型不能为空")
    private LendTypeCode lendType;

    /**
     * 同 loan 的 businessType
     */
    @NotBlank(message = "accountType 账户类型不能为空")
    private String accountType;

    /**
     * 接口版本，禁止外部使用
     */
    private String version;

    /**
     * 业务类型标签
     * 如果多个，使用英文「,」隔开
     * 接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND
     */
    private String bizTypeTag;

    private Map<String, Object> extendInfo;

    /**
     * 放款资方
     */
    private String bank;
    /**
     * 资方资产编号
     */
    private String assetId;

    @ApiModelProperty(value = "扩展输入项")
    private Map<String, Object> extInputField;

    @ApiModelProperty(value = "是否支持轻资产预借款")
    private Boolean rejectLightPreLoan;

    @ApiModelProperty(value = "是否支持对客额度展示")
    private Boolean customerLimitSupport;

    /**
     * 内部使用，跟踪流水号
     */
    private String traceSerial;
}
