package cn.caijiajia.channelcoreapi.domain.applycenter;

import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <pre>
 * 进件审核业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplyAuditBO {

    /**
     * 用户Id
     */
    private String uid;
    /**
     * 渠道用户Id
     */
    private String cuid;
    /**
     * 进件流水号
     */
    private String lawId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 错误码
     */
    private String errorCode;
    /**
     * 错误信息
     */
    private String reason;
    /**
     * 审核状态
     */
    private CreditAuditStatus result;
    /**
     * 具体审核详情
     */
    private List<AuditResult> auditResultDetail;

    /**
     * 同步是否成功
     */
    private Boolean syncSuccess = false;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 产品码
     */
    private String productCd;


}
