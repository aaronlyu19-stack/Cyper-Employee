package cn.caijiajia.lendengine.bo;

import lombok.*;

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
public class LendPlanRespCache {

    private LendPlanResp lendPlanResp;

    private String bizKey;

    private String versionNo;

}
