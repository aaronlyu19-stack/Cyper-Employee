package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 还款确认响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjRepayConfirmRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 5910456919138540096L;

    //短信验证码
    private String smsCode;
    //申请单号
    private String applyNo;
    //用户标识
    private String uniqueId;
    //还款流水号
    private String repayNo;


}
