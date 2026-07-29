package cn.caijiajia.lendfacade.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendfacade.common.constans.LendRouteWayEnum;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;

/**
 * @author zengxiaojie
 */
@Data
@ApiModel(value = "借款路由请求")
public class LendRouteRequest implements ILogExtend {
    /**
     * 用户编号
     */
    @ApiModelProperty(value = "uid")
    @NotEmpty(message = "uid不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;
    /**
     * 业务类型
     * 参见BizTypeCode
     */
    @ApiModelProperty(value = "业务类型")
    @NotEmpty(message = "bizType不能为空")
    @Pattern(regexp = "BALANCE_TRANSFER|CASH|LARGE_LOAN|HUGE_LOAN|JXD|JXD_API|ENJOY_PAY|FLASH_PAY|HUGE_LOAN_OFFLINE|BUSINESS_LOAN|CREDIT_TRANSACTION|HB_IMPREST", message = "bizType的值不支持")
    private String bizType;

    @ApiModelProperty(value = "借款类型，预借款或正式借款「LOAN、PRELOAN」")
    private String lendType;

    /**
     * 借款发起渠道
     */
    @NotEmpty(message = "lendSource不能为空")
    @ApiModelProperty(value = "借款发起渠道")
    private String lendSource;

    @ApiModelProperty(value = "借款金额")
    @Min(value = 1, message = "借款金额必须大于等于1")
    private Integer lendAmount;

    @ApiModelProperty(value = "期数")
    @Min(value = 1, message = "借款期数必须大于等于1")
    private Integer stage;

    @ApiModelProperty(value = "还款方式")
    private String repayType;

    @NotEmpty(message = "bizSerial流水号不能为空")
    @ApiModelProperty(value = "业务唯一流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

    @NotEmpty(message = "assetType资产类型不能为空")
    @ApiModelProperty(value = "资产类型")
    @Pattern(regexp = "HEAVY|LIGHT", message = "assetType不支持")
    private String assetType;

    @ApiModelProperty(value = "资方bank")
    private String bank;

    @ApiModelProperty(value = "资方assetId")
    private String assetId;

    @ApiModelProperty(value = "优惠券Id")
    private String couponId;

    @ApiModelProperty(value = "排除的资方bank")
    private List<String> excludeBanks;

    @ApiModelProperty(value = "调用方式")
    private LendRouteWayEnum lendRouteWay;

    @ApiModelProperty(value = "产品编码")
    private String productCd;

    @ApiModelProperty(value = "接口版本")
    private String serviceVersion;

    /**
     * 利率为 23.99% 时，传值：23.99
     */
    @ApiModelProperty(value = "真实年化费率，" +
            "利率为 23.99% 时，传值：23.99")
    private String actualAnnualFeeRate;

    /**
     * 业务类型标签
     * 如果多个，使用英文「,」隔开
     * 接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND
     */
    @ApiModelProperty(value = "业务类型标签，" +
            "如果多个，使用英文「,」隔开" +
            "接受传入值：ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND")
    private String bizTypeTag;

    @ApiModelProperty(value = "扩展输入项")
    private Map<String,Object> extInputField;

    @ApiModelProperty(value = "还款卡ID")
    private String repayCardId;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }
}
