
package cn.caijiajia.hbloandeal.bo.card;


import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResignBo {
    /**
     * 是否需要展示
     */
    private boolean needSign;

    /**
     * 类型， payment,docking,alipay
     */
    private String type;

    /**
     * 资方类型
     */
    private List<BankAssetBo> bankList;

    /**
     * 拓展字段
     */
    private Object extend;


}
