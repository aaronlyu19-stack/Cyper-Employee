package cn.caijiajia.channelcore.service.bo.credit;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.*;


/**
 * <pre>
 * 进件策略入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditStrategyOutBo extends AbstractSerializable {

    private static final long serialVersionUID = -579494721429145273L;

    /**
     * 重撞库结果标签
     */
    private String heightFlag;
    /**
     * 轻撞库结果标签
     */
    private String lightFlag;

}
