package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 还款提交结果
 *
 * @author liMingLiang
 * @date 2018/11/9
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplySubmitOutput {
    /**
     * 还款流水号
     */
    private String bizSerial;
    /**
     * 还款申请号
     */
    private String repayApplyNo;
    /**
     * 还款提交状态
     */
    private RepayStatus status;
    /**
     * 描述信息
     */
    private String desc;
    /**
     * 错误码
     */
    private String code;
    /**
     * 开发描述信息，会随时改变，不可用于代码逻辑
     */
    private String developMsg;

    /**
     * 扩展信息（为添加 微信支付时调起支付参数 新增该字段，2021年01月28日14:31:52）
     */
    private Map<String, Object> extend;

    /**
     * 轻资产同步还款 Vl3.2.0 - 是否需要验码
     */
    private Boolean verifyRequired;

    /**
     * 轻资产同步还款 Vl3.2.0 - 发码手机号（脱敏）
     */
    private String verifyMobile;
}
