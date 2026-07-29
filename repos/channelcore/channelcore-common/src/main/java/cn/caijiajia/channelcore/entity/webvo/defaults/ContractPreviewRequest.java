package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractPreviewRequest extends RestFulRequestBody {


    private static final long serialVersionUID = 469095176377941110L;

    @NotNull(message = "协议 id")
    @Valid
    private String contractId;

    @NotNull(message = "渠道用户id")
    @Valid
    private String cuid;

    /**
     * 渠道订单号
     */
    private String thirdOrderNo;


}
