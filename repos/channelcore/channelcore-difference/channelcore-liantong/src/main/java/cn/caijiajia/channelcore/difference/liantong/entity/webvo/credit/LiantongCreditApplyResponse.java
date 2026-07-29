package cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongCreditApplyResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563616L;

    private String hzfCreditNo;

    private String status;

    private String resultMsg;

    private String resultCode;

    private String creditTime;
}
