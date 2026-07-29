package cn.caijiajia.channelcoreapi.api.handler.bean.contract;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 查询协议列表返回参数
 *
 * @author 黄士民
 * @date 2025/2/28 15:59
 */
@Getter
@Setter
@Accessors(chain = true)
public class ContractListQueryResp extends BaseResp {

    private static final long serialVersionUID = -6177594458441207947L;
    /**
     * 协议列表
     */
    private List<ContractInfoBO> contractList;

    /**
     * 资方名称
     */
    private List<String> bankNames;

}
