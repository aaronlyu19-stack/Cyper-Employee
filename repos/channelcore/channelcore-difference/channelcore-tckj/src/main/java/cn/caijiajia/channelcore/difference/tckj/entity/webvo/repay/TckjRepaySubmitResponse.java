package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 18:42
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepaySubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = -412939476640307044L;

    /**
     * 状态码
     * 0，还款成功；
     * 1，还款失败；
     * 2，还款处理中；
     * 3，跳转机构url；
     * 4，发送短信验证码
     */
    private Integer status;

    /**
     * 原因描述
     * 有还款中的订单，暂不能还
     */
    private String desc;

    /**
     * 还款地址
     * status=3 不能为空
     * 视机构情况而定，如果需跳转机构页支付还款，则需要返回该值。回跳地址会在请求时穿过去。fromUrl=xxx
     */
    private String repayUrl;

    /**
     * 短信验证码
     * status=4 不能为空
     * 短信验证码长度。4.或者6
     */
    private String cardSign;

    /**
     * 失败类型
     */
    private String failType;
}
