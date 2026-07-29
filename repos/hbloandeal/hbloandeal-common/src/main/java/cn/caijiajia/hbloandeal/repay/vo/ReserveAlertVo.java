package cn.caijiajia.hbloandeal.repay.vo;

import lombok.*;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/5/28 11:14 上午
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReserveAlertVo {

    /**
     * 是否需要专业
     */
    Boolean nextPage = false;

    /**
     * 确认框标题
     */
    private String title;

    /**
     * 确认框信息
     */
    private String content;

    /**
     * 客户端埋点
     */
    private String trackName;
}
