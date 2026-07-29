package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 还款提交响应
 *
 * @author: wuqingwu
 * @create: 2025/02/12 10:50
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepaySubmitResp extends BaseResp {
    private static final long serialVersionUID = -1865662904093126433L;

    /**
     * 还款流水号，用于唯一标识一笔还款记录。
     */
    private String channelRepaySerial;
    /**
     * 内部还款流水号。
     */
    private String repaySerial;
    /**
     * 还款状态，有以下几种取值：
     * <ul>
     *     <li>S：还款成功</li>
     *     <li>F：还款失败</li>
     *     <li>P：还款处理中</li>
     * </ul>
     */
    private String repayStatus;

}
