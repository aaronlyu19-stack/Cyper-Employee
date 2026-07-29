package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 你我贷授信查询响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdQueryCreditResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = 1554242662037363215L;
    /**
     * 业务响应码
     */
    private Integer bizCode;
    /**
     * 详情
     */
    private String desc;
    /**
     * 业务响应码
     */
    private Long auditTime;
    /**
     * 嘉银进件ID
     */
    private String orderId;
    /**
     * 审批金额(分）
     */
    private Integer approvedAmount;
    /**
     * 最小借款金额(分）
     */
    private Integer minAmount;
    /**
     * 调整试算、借款金额最小步长(分）
     */
    private Integer step;
    /**
     * 额度有效期
     */
    private Long validBefore;
    /**
     * 审批期限
     */
    private Integer periods;
    /**
     * 借款可选期限
     */
    private String optPeriods;
    /**
     * 利率类型（IRR24，IRR36，APR24，APR36）
     */
    private String fundRate;
    /**
     * 综合年化利率
     */
    private String compositeRate;
    /**
     * 放款机构
     */
    private String lendingInstitutions;
    /**
     * 还款方式：
     * 1.等额本息；（默认）
     * 2.等额本金；先息后本
     */
    private String repaymentMethod;

}
