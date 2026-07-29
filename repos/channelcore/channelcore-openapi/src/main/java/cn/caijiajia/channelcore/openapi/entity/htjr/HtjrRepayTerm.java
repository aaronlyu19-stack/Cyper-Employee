package cn.caijiajia.channelcore.openapi.entity.htjr;

import lombok.*;

import java.io.Serializable;

/**
 * 还款请求期次明细
 *
 * @author wuxiaoxing
 * @date 2024/7/5 17:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepayTerm implements Serializable {

    private static final long serialVersionUID = 2621370393935532517L;
    /**
     * 期次
     */
    private Integer term;
    /**
     * 还款金额
     */
    private Integer amount;

}
