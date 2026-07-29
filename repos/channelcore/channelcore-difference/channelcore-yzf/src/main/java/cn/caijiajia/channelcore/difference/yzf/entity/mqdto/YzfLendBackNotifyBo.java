package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfLendBackNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 4521126561831213730L;

    private String orderNo;

    private Long amount;

    private String changeType;
}
