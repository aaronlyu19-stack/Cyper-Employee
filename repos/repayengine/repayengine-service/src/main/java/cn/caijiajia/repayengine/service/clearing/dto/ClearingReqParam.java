package cn.caijiajia.repayengine.service.clearing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/5/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingReqParam {

    /**
     * 是否已理赔
     */
    private Boolean claimed;

    /**
     * 清分标识
     */
    private String splitAmountFlag;
}
