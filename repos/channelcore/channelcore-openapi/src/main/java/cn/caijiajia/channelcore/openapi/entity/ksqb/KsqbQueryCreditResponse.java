package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditApplyState;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 快手授信结果查询响应
 *
 * @author wuxiaoxing
 * @date 2024/5/10 17:46
 */
@Data
@Accessors(chain = true)
public class KsqbQueryCreditResponse {
    /**
     * 响应码，参考“通用接口响应码sheet”
     */
    private String code;
    /**
     * 响应描述
     */
    private String msg;

    /**
     * 授信申请状态
     *
     * @see KsqbCreditApplyState
     */
    @JSONField(name = "credit_apply_state")
    private String creditApplyState;

    /**
     * 授信申请状态说明
     */
    @JSONField(name = "credit_apply_result_remark")
    private String creditApplyResultRemark;

    /**
     * 内部授信流水号
     */
    @JSONField(name = "institution_credit_apply_no")
    private String institutionCreditApplyNo;

}
