package cn.caijiajia.hbloandeal.bo.supplement;


import cn.caijiajia.hbloandeal.lend.v2.common.LoanSupplementInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 补件列表Item返回
 *
 * @author gyk
 * @date 2023/04/25 10:06 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementUpperItemBo {

    // 补件项列表
    private List<LoanSupplementInfo.Item> needSupplementItems;

    // 剩余跳过次数
    private Integer supplementSkipUpperLimit;

}
