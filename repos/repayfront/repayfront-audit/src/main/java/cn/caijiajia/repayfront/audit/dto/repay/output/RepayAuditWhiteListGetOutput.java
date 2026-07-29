package cn.caijiajia.repayfront.audit.dto.repay.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAuditWhiteListGetOutput {

    /**
     * 是否包含在白名单中
     */
    private Boolean contained;

    /**
     * 操作人，目前只能返回白名单添加人
     */
    private String operator;
}
