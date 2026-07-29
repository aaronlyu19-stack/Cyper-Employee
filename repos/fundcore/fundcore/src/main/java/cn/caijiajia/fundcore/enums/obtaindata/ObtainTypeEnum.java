package cn.caijiajia.fundcore.enums.obtaindata;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 获取数据方式枚举
 * 1. RPC：通过调用其他服务的接口获取数据。
 * 2. FEATURE：通过调用其他服务的特征接口获取数据。
 * 3. MYSQL：通过查询数据库获取数据。
 * 4. SPEL：通过自定义表达式获取数据。
 * @author 黄士民
 * @date 2025/11/23 00:19
 */
@Getter
@AllArgsConstructor
public enum ObtainTypeEnum {

    RPC("服务调用"),
    FEATURE("特征调用"),
    MYSQL("数据库"),
    SPEL("自定义表达式"),

    ;

    private String desc;
}
