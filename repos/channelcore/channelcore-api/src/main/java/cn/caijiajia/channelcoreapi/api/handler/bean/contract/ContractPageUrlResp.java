package cn.caijiajia.channelcoreapi.api.handler.bean.contract;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取协议页面地址返回参数
 *
 * @author 黄士民
 * @date 2025/2/28 15:45
 */
@Getter
@Setter
@Accessors(chain = true)
public class ContractPageUrlResp extends BaseResp {

    private static final long serialVersionUID = 1746327833657529687L;
    /**
     * 协议页面标题
     */
    private String title;

    /**
     * 协议页面地址
     */
    private String contractPageUrl;
}
