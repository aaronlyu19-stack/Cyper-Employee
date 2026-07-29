package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 还款提交响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepaySubmitResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -7275520282985774862L;
    /**
     * 还款外部订单号	合作方的还款订单号，需唯一
     */
    private String outOrderNo;

}
