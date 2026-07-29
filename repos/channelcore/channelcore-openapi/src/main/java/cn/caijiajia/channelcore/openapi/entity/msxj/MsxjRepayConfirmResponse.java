package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 还款确认响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MsxjRepayConfirmResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -4240734148221637920L;
    /**
     * 结果
     * 0处理中 1成功 2拒绝
     */
    private String result;
    /**
     * 资方还款流水号
     */
    private String partnerRepayNo;
    /**
     * 原始原因
     */
    private String rejectReason;
    /**
     * 映射码
     */
    private String rejectCode;

}
