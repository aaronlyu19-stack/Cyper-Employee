package cn.caijiajia.customercenter.customer.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户信息变更的数据快照
 *
 * @author 林选伟
 * @date 2024/5/2 13:58
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSnapshotPo {
    /**
     * 变更前的数据快照
     */
    private CustomerTotalInfo before;
    /**
     * 变更后的数据快照
     */
    private CustomerTotalInfo after;

    /**
     * 数据识别信息
     */
    private String recognitionInfoJson;

}
