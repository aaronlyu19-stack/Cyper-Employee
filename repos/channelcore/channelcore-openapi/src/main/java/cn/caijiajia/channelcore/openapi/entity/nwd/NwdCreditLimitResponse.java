package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 你我贷额度查询响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdCreditLimitResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -4579651997065672773L;
    /**
     * 授信总额度
     */
    @Builder.Default
    private Integer creditAmount = 0;
    /**
     * 剩余可用额度
     */
    @Builder.Default
    private Integer remainAmount = 0;
    /**
     * 用户支持的期数
     */
    private Integer periods;
    /**
     * 当前额度状态
     * 0：额度正常  1：额度冻结（不可用）
     * 2: 额度提升
     * 3：额度降低
     * 4：额度失效可再次进件
     */
    private String status;

}
