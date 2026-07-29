package cn.caijiajia.lendengine.common.resp;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendApplyConfirmResp {

    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
    /**
     * 订单编号
     */
    private String orderNo;

    private String loanAuditStatus;
    /**
     * 风控审核拒绝原因
     */
    private String refuseReason;

    private String lendCardId;
}
