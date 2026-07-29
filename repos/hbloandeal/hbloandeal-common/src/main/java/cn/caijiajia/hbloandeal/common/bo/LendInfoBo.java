package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/2/17 3:30 PM
 * 根据loanlifetoken获取到的借款流程相关的参数信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendInfoBo {

    /**
     * 资方bank
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

}
