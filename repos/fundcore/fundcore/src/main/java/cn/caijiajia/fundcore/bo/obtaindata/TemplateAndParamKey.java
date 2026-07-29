package cn.caijiajia.fundcore.bo.obtaindata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 体系取数模板&参数Key
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 11:56
 * @Version 1.0
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemplateAndParamKey {

    /**
     * 体系取数模板
     */
    private String tmplKey;

    /**
     * 执行顺序
     */
    private Integer order;

    /**
     * 取数所需key值
     * <p>
     * 整个取数过程中所需的param的key，
     * 当params中缺少值时，会从已查询到的结果中取对应key的值
     */
    private List<String> paramKeys;

}