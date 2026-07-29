package cn.caijiajia.lendengine.bo;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 借款方案保存类
 *
 * @author gyk
 * @date 2022/12/5 5:22 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanCacheSaveReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "loanLifeToken 不能为空")
    private String loanLifeToken;

    @NotNull(message = "commonResp 不能为空")
    private CommonResp commonResp;

}
