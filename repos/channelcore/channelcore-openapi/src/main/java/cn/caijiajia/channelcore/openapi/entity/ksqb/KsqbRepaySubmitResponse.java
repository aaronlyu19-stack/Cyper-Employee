package cn.caijiajia.channelcore.openapi.entity.ksqb;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;

/**
 * 还款提交响应
 * @author wuxiaoxing
 * @date 2024/5/10 17:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbRepaySubmitResponse implements Serializable {
    private static final long serialVersionUID = 5414492657810082951L;
    /**
     * 响应码，参考“通用接口响应码sheet”
     */
    private String code;
    /**
     * 响应描述
     */
    private String msg;

    /**
     * 资方还款申请单号
     */
    @JSONField(name = "institution_repay_apply_no")
    private String institutionRepayApplyNo;
    /**
     * 还款申请状态
     */
    @JSONField(name = "repay_apply_state")
    private String repayApplyState;
    /**
     * 还款申请结果描述
     */
    @JSONField(name = "repay_apply_result_remark")
    private String repayApplyResultRemark;
    /**
     * 还款成功时间
     */
    @JSONField(name = "repay_success_time")
    private String repaySuccessTime;
    /**
     * 短信发送标识
     */
    @JSONField(name = "institution_sms_session_id")
    private String institutionSmsSessionId;

}
