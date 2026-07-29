package cn.caijiajia.paymentengine.wrapper.fund;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 资金信息
 *
 * @author: wuqingwu
 * @create: 2024/12/20 14:29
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
