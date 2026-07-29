package cn.caijiajia.channelcore.difference.skzx.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;

/**
 * <pre>
 * 360数科智信响应基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
public class SkzxBaseResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 6034725932275731629L;

    /**
     * 原因码
     */
    private String reasonCode;
    /**
     * 原因
     */
    private String reasonMsg;
}
