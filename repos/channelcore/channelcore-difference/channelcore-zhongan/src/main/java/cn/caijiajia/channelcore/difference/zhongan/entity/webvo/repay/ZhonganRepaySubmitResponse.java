package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepaySubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String outerRepayNo;
    private String status;
    private String resultCode;
    private String resultMsg;
}
