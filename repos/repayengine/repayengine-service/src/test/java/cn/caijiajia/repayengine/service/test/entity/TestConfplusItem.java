package cn.caijiajia.repayengine.service.test.entity;

import cn.caijiajia.repayengine.service.test.constants.ConfplusTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestConfplusItem {

    /**
     * 配置项名称
     */
    private String configName;
    /**
     * 配置项类型
     */
    private ConfplusTypeEnum type;
    /**
     * 配置项值域
     */
    private Object configValue;

}
