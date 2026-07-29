package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/11/9
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交结果返回")
public class RepayApplyResp {

    @ApiModelProperty("还款请求流水号，调用方自定义流水")
    private String bizSeries;

    @ApiModelProperty("还款申请号，repayengine生成，一次还款申请的唯一标识")
    private String repayApplyNo;

    @ApiModelProperty("还款提交状态，不为空")
    private RepayStatus status;

    @ApiModelProperty("描述信息")
    private String desc;

    @ApiModelProperty("开发描述信息，会随时改变，不可用于代码逻辑")
    private String message;

    @ApiModelProperty("错误码")
    private String code;

    /**
     * 微信支付时调起支付参数 新增该字段，2021年01月28日14:31:52
     */
    private Map<String, String> weChatParams;
    /**
     * 三方支付时调起支付参数 新增该字段
     */
    private Map<String, String> thirdPayParams;

}
