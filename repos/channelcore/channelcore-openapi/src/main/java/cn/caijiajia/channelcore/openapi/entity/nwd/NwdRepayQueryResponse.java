package cn.caijiajia.channelcore.openapi.entity.nwd;

import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * 你我贷还款结果查询
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NwdRepayQueryResponse extends RepayQueryResponse {

    private static final long serialVersionUID = -9096864547519709359L;
    /**
     * 授信进件号
     */
    private String applyNo;
    /**
     * 你我贷还款类型
     */
    private Integer repayType;
    /**
     * 还款来源
     */
    private Integer paySource;
}
