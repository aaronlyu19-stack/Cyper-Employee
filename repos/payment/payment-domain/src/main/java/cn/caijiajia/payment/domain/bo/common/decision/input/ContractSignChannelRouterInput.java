package cn.caijiajia.payment.domain.bo.common.decision.input;

import cn.caijiajia.payment.domain.bo.validation.GetContractValidationChannelBo;
import lombok.Data;

import java.util.List;

/**
 * ContractSignChannelRouterInput
 *
 * @author kancy
 * @date 2020/11/11 0:19
 */
@Data
public class ContractSignChannelRouterInput extends ChannelRouterInput{
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行卡类型
     * CREDIT、DEBIT
     */
    private String bankCardType;

    /**
     * 协议签约的渠道
     * 多个渠道，逗号分隔
     */
    private String contractSignSuccessChannelList;

    /**
     * 签约成功信息
     */
    private List<GetContractValidationChannelBo.SignContractSuccessInfo> signContractSuccessInfoList;

    /**
     * 协议签约场景
     */
    private String signContractScene;

    /**
     * 外部指定优先使用的签约渠道
     */
    private List<String> prioritySignChannelList;

    private String loanLifeToken;

    private long amount;

    /**
     * 交易来源渠道（app/api（vivo、duxiaoman 等））
     */
    private String channel;

}
