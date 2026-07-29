package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import lombok.*;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 16:09
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
public class NegotiateRepayConfirmResp extends NegotiateRepayBaseResp implements Serializable {
    private static final long serialVersionUID = 1093300353610394961L;
}
