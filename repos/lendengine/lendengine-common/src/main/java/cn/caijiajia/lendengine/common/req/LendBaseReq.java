package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.tradecommon.logmonitor.base.ITraceSerial;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 13:23
 * @Description:
 */
@Data
@ApiModel("借款引擎通用请求")
public class LendBaseReq implements ITraceSerial {
    /**
     * 用户编号
     */
    @ApiModelProperty(value = "uid")
    @NotEmpty(message = "uid不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;
    /**
     * 业务类型
     * 参见 cn.caijiajia.lendengine.constant.BizTypeCode，这个字段没有可用的枚举。
     */
//    @NotEmpty(message = "bizType不能为空")
//    @Pattern(regexp = "BALANCE_TRANSFER|CASH|LARGE_LOAN|HUGE_LOAN|JXD|JXD_API|ENJOY_PAY|FLASH_PAY|HUGE_LOAN_OFFLINE|BUSINESS_LOAN|CREDIT_TRANSACTION|HB_IMPREST", message = "bizType的值不支持")
    @ApiModelProperty(value = "业务类型")
    private String bizType;

    /**
     * 借款发起渠道
     * 新接入渠道需要保证和AC的渠道表保持一致
     * 这个可以传入二级渠道或者别名
     */
    @ApiModelProperty(value = "借款发起渠道")
    @NotEmpty(message = "lendSource不能为空")
    private String lendSource;
    /**
     * 产品编码,同产品工厂编码
     */
    @ApiModelProperty(value = "产品编码，同产品工厂编码")
    private String productCd;

    /**
     * 内部使用，跟踪流水号
     */
    private String traceSerial;

}
