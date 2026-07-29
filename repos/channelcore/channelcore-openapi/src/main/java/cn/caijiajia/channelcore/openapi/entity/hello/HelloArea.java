package cn.caijiajia.channelcore.openapi.entity.hello;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * HELLO省市区
 * @author wuxiaoxing
 * @date 2024/8/28 17:36
 */
@Getter
@Setter
public class HelloArea implements Serializable {
    private static final long serialVersionUID = -8501352811126831109L;
    // code
    private String code;
    // 地区名
    private String name;
    // 级别
    private String level;
    // 下级
    private List<HelloArea> children = Lists.newArrayList();
}
