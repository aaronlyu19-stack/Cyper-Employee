package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资方bo
 *
 * @author: 黄昊
 * @date: 2025/6/23 11:30 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetBo {

    /**
     * 资方bank
     */
    private String assetBank;


    /**
     * 资金包
     */
    private String assetId;

}
