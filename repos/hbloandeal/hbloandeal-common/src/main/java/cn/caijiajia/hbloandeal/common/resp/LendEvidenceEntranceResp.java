package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款凭证入口返回值
 *
 * @author weiguangshuai
 * @date 2022/8/10 15:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendEvidenceEntranceResp {
    /**
     * 是否暴露借款凭证入口
     */
    private boolean entranceFlag;
    /**
     * 用户是否已经提交凭证
     */
    private boolean existFlag;
}
