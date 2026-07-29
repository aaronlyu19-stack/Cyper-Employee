package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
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
public class RepayApplySubmitResp implements ILogExtend{

    @ApiModelProperty("流水号「原始请求」")
    private String bizSeries;

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("还款提交状态")
    private RepayStatus status;

    @ApiModelProperty("描述信息")
    private String desc;

    @ApiModelProperty("开发描述信息，会随时改变，不可用于代码逻辑")
    private String developMsg;

    @ApiModelProperty("错误码")
    private String code;

    /**
     * 扩展信息（为添加 微信支付时调起支付参数 新增该字段，2021年01月28日14:31:52）
     */
    private Map<String, Object> extend;

    /**
     * 是否需要验码（轻资产同步还款 Vl3.2.0 特有）
     */
    @ApiModelProperty("是否需要验码")
    private Boolean verifyRequired;

    /**
     * 验码手机号（轻资产同步还款 Vl3.2.0 特有，脱敏）
     */
    @ApiModelProperty("验码手机号")
    private String  verifyMobile;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put(CommonConst.STATUS, status);
        map.put(CommonConst.MSG, desc);
        map.put(CommonConst.DEVMSG, developMsg);
        map.put(CommonConst.EXTEND, extend);
        map.put(CommonConst.CODE, code);
        return map;
    }
}
