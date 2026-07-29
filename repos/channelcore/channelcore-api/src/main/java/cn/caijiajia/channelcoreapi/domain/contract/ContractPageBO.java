package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 查看协议页面业务对象
 *
 * @author 黄士民
 * @date 2025/2/28 15:56
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractPageBO {

    private String channel;

    private String cuid;

    /**
     * 协议页面
     */
    private ContractPageScene contractPage;

    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum businessType;

    /**
     * 内部uid
     */
    private String uid;

    /**
     * 内部订单号 贷后签章场景必传
     */
    private String orderNo;

    private List<ContractPage> contractList;

    /**
     * 标题
     */
    private String title;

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
     * 资金包
     */
    private List<String> assetIds;

    @Getter
    @Setter
    @ToString
    public static class ContractPage {
        /**
         * 协议地址
         */
        private String contractUrl;

        /**
         * 协议名称
         */
        private String contractName;
    }
}
