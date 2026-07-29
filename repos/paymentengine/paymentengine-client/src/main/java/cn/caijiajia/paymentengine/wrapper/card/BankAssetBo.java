package cn.caijiajia.paymentengine.wrapper.card;

import lombok.*;

/**
 * 资金包信息
 *
 * @author: wuqingwu
 * @create: 2024/11/28 10:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankAssetBo {

    /**
     * 资方
     */
    private String assetBank;
    /**
     * 资金包
     */
    private String assetId;
}
