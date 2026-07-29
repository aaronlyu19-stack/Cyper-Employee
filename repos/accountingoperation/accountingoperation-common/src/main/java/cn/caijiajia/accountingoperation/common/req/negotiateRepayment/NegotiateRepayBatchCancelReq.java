package cn.caijiajia.accountingoperation.common.req.negotiateRepayment;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/8 11:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NegotiateRepayBatchCancelReq implements Serializable {
    private static final long serialVersionUID = -1907351707064104326L;

    @ApiModelProperty(value = "申请流水号列表")
    private List<String> bizSerials;
}
