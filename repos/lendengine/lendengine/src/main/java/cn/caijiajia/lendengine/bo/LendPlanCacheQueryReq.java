package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 借款方案获取类
 *
 * @author gyk
 * @date 2022/12/5 5:22 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanCacheQueryReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "loanLifeToken 不能为空")
    private String loanLifeToken;
}
