package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayBatchCancelDto;
import lombok.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/8 11:12
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NegotiateRepayBatchCancelResp extends NegotiateRepayBaseResp{
    private static final long serialVersionUID = -5524509745051346036L;

    private NegotiateRepayBatchCancelDto data;
}
