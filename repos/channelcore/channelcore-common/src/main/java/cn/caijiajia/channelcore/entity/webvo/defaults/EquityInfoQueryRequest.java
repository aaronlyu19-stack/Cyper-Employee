package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquityInfoQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 224109240112638760L;

    /**
     * 用户选择的金额/分
     */
    @NotNull
    private Integer amount;

    /**
     * 合作方用户ID
     */
    @NotBlank
    private String userId;
}
