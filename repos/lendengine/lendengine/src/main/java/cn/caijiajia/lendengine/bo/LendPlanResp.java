package cn.caijiajia.lendengine.bo;

import lombok.*;

import java.util.List;

/**
 * 借款方案返回
 *
 * @author gyk
 * @date 2022/11/28 5:07 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanResp {

    private String bizType;

    private String productCode;

    private List<RepaymethodBo> repaymethods;

    private String strategyKey;

    /**
     * 校验是否通过
     */
    private Boolean checkPass;

    /**
     * 校验拦截原因
     */
    private String checkMsg;
}
