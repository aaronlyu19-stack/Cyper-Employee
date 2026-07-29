package cn.caijiajia.accountingoperation.bo.adjust;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 小贷账调账配置
 * @author: xiajiyun
 * @createDate: 2022-06-28 7:51 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdjustFocusLoanCoreBO {

    /**
     * assetId
     */
    private String assetId;

    /**
     * 渠道
     */
    private String channel;

}
