package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * 功能描述：默认要展示的卡信息
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/8/30 6:54 下午
 */

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DisplayDefaultCardBo {

    /**
     * bank
     */
    private String bank;

    /**
     * 资产包
     */
    private String assetProductId;

    /**
     * 展示资方的名称
     */
    private String institutionName;

    /**
     * 轻重资产,light,heavy
     */
    private String assetType;

    /**
     * 授信状态的key
     */
    private String creditKey;

}
