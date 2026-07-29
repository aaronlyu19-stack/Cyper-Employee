package cn.caijiajia.channelcore.service.bo.access;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.*;

import java.util.List;


/**
 * <pre>
 * 撞库策略入参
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
public class AccessStrategyOutBo extends AbstractSerializable {

    private static final long serialVersionUID = 7318391528638590715L;

    /**
     * 撞库模式
     */
    private List<AccessMode> accessModes;


    /**
     * 撞库模式
     */
    @Getter
    @Setter
    public static class AccessMode {
        /**
         * 渠道名称
         */
        private String channel;
        /**
         * 撞库类型
         */
        private String accessType;
        /**
         * 轻资产资方
         * 撞库类型为轻资产时才会返回
         */
        private String fundName;
    }

}
