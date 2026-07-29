package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayQueryDto;
import lombok.*;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 16:25
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NegotiateRepayQueryRecordResp extends NegotiateRepayBaseResp{
    private static final long serialVersionUID = 3438838663936487911L;

    private NegotiateRepayQueryDto data;
}
