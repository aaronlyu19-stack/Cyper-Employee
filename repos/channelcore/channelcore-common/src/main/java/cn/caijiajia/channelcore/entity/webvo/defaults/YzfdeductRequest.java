package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfdeductRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1063573875315918067L;

    private String orderNo;
    private String deductSeqNo;

}
