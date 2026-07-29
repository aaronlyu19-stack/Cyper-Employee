package cn.caijiajia.channelcore.openapi.entity.ksqb;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;

/**
 * 快手借款提交响应
 * @author wuxiaoxing
 * @date 2024/5/10 17:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbLendSubmitResponse implements Serializable {
    private static final long serialVersionUID = 1914982876490381557L;
    /**
     * 响应码，参考“通用接口响应码sheet”
     */
    private String code;
    /**
     * 响应描述
     */
    private String msg;
    /**
     * 资方借款申请单号
     */
    @JSONField(name = "institution_loan_apply_no")
    private String institutionLoanApplyNo;
    /**
     * 借款申请状态
     */
    @JSONField(name = "loan_apply_state")
    private String loanApplyState;
    /**
     * 借款申请结果描述
     */
    @JSONField(name = "loan_apply_result_remark")
    private String loanApplyResultRemark;
    /**
     * 短信发送标识
     */
    @JSONField(name = "institution_sms_session_id")
    private String institutionSmsSessionId;

}
