package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 不合作资方配置信息
 *
 * @author 黄昊
 * @date 2024/7/15 7:37 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UncooperativeAssetInfoV2 {

    /**
     * 弹窗信息
     */
    private String popupMsg;

    /**
     * 资方名称
     */
    private String assetName;

    /**
     * 联系方式信息
     */
    private String contactInfo;

}
