package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

/**
 * 资金方配置信息
 *
 * @author: wuqingwu
 * @create: 2025/01/06 17:34
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundAssetInfoBo {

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
     * 发布状态 true 已发布,false 未发布
     */
    private Boolean publishStatus;
    /**
     * 是否下线,true 已下线,false 未下线
     */
    private Boolean isOffLine;
}
