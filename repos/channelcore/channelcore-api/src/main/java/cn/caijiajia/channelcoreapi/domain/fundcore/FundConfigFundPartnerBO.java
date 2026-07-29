package cn.caijiajia.channelcoreapi.domain.fundcore;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 资金配置-基础资金方配置
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class FundConfigFundPartnerBO {
    /**
     * 资金方编号
     */
    private String bankCode;
    /**
     * 资金方名称
     */
    private String bankName;
    /**
     * 资金包编号
     */
    private String assetId;
    /**
     * 资金包名称
     */
    private String assetName;
    /**
     * 资产属性
     */
    private String assetAttribute;
    /**
     * 资金方属性
     */
    private String fundAttribute;
    /**
     * 合作模式
     */
    private String cooperateModel;
    /**
     * 总开关
     */
    private Boolean totalSwitch;
    /**
     * 发布状态
     */
    private Boolean publishStatus;
}
