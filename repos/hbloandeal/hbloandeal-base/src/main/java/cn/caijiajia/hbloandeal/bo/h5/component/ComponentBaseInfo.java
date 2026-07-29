package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 组件基础信息
 *
 * @author hh～～
 * @date 2022/2/25 下午6:46
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComponentBaseInfo {

    /**
     * 组件类型
     */
    private String componentType;

    /**
     * 组件key
     */
    private String componentKey;

}
