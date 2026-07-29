package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongRepaySubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String hzfRepayNo;
    private String status;
    private String resultMsg;

}
