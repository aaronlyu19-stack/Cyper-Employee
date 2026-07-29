package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * <pre>
 * 渠道扩展输入项
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/13
 */
@Getter
@Setter
@ToString
public class CreditApplyExtendFacts extends CreditApplyReq.CreditApplyChannelExtendFacts {
    private static final long serialVersionUID = 8733236554658366702L;

    /**
     * 授信额度
     */
    private Integer creditLimit;
    /**
     * 额度账户到期时间
     */
    private LocalDateTime riskAccountExpireDate;
    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum businessTypeEnum;
    /**
     * 授信用户重复进件信息
     */
    @JSONField(name = "api_appen_audit_apply_is_repeat_risk_mark")
    private String applyIsRepeatRiskMark;
    /**
     * 是否swap客群
     */
    @JSONField(name = "if_swap_in")
    private String ifSwapIn;

    /**
     * 审核状态
     */
    private CreditAuditStatus creditAuditStatus;

}
