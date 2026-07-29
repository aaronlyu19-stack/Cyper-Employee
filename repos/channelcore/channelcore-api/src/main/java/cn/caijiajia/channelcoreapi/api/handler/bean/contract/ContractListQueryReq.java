package cn.caijiajia.channelcoreapi.api.handler.bean.contract;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 协议列表查询请求参数
 *
 * @author 黄士民
 * @date 2025/2/28 15:59
 */
@Getter
@Setter
@Accessors(chain = true)
public class ContractListQueryReq extends BaseReq {

    private static final long serialVersionUID = -7519133762289329921L;
    /**
     * 协议场景
     */
//    @NotNull(message = "contractScene不能为空")
    private ContractPageScene contractScene;

    /**
     * 协议场景列表--携程协议查询使用
     */
    private List<ContractPageScene> contractScenes;

    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 借款流水号
     */
    private String lendSerial;

    /**
     * 借款金额
     */
    private Integer amount;
}
