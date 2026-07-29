package cn.caijiajia.customercenter.template.sdk;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.customeroperation.common.vo.CustomerEnumConfigVO;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * 功能: 模板枚举配置
 *
 * @author 刘豪
 * @date 2025/11/27
 */
@AppConf
@Getter
public class TemplateEnumConfig {
    /**
     * 模板枚举配置
     */
    @ConfElement(name = "customer_enum_config")
    private Map<String, List<CustomerEnumConfigVO>> templateEnumConfig= Maps.newHashMap();

    /**
     * 模板字段转换配置(兼容不标准的字段，比如传入10，标准是未婚，则返回未婚)
     * {
     *     "marrige": {
     *         "未婚": [
     *             "10"
     *         ]
     *     },
     *     "nation": {
     *         "汉": [
     *             "汉族"
     *         ]
     *     }
     * }
     */
    @ConfElement(name = "customer_field_trans_config")
    private Map<String, Map<String,List<String>>> templateFieldTransConfig= Maps.newHashMap();
}
