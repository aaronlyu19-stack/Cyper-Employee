package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/7/25
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LargeLoanConfig {
    /**
     * 是否开启大额贷「1：开启，0：关闭」
     */
    Integer isOpen;

    /**
     * 原主页有借现金和打白条等两张副卡片，需移除一张以添加大额贷卡片，设置需移除的卡片
     * 该值需设为：BALANCE_TRANSFER、CREDIT_TRANSACTION或CASH
     */
    String removedBusinessType;
    /**
     * 大额贷产品信息列表
     */
    List<LargeLoanBank> banks;


    @Data
    public class LargeLoanBank {
        String bank;
        String assetId;
    }
}
