package cn.caijiajia.lendengine.configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * 身份证信息校验配置
 *
 * @author 付晓飞
 * @date 2023/9/20 4:34 下午
 */
@Getter
@Setter
public class IdentificationInfoCheckConfig {

    /**
     * 属性
     */
    private String field;

    /**
     * 是否校验
     */
    private boolean check = false;

}
