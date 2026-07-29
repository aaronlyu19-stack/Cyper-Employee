package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcore.constants.contract.ContractEquityModel;
import cn.caijiajia.channelcore.constants.contract.ContractJointModel;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 协议列表业务对象
 *
 * @author 黄士民
 * @date 2025/3/3 15:33
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractListQueryBO extends BaseBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;
    /**
     * 协议场景
     */
    private ContractPageScene contractScene;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum businessType;
    /**
     * 协议场景
     */
    private String sceneType;
    /**
     * 担保模式
     */
    private List<String> guaranteeModels;
    /**
     * app
     */
    private String fromApp;
    /**
     * 资方
     */
    private List<String> banks;

    /**
     * 资方名称
     */
    private List<String> bankNames;

    /**
     * 资金包
     */
    private List<String> assetIds;
    /**
     * 协议列表
     */
    List<ContractInfoBO> contractInfoBOList;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 权益模式
     */
    private ContractEquityModel equityModel;

    /**
     * 联合贷模式
     */
    private ContractJointModel jointModel;
}
