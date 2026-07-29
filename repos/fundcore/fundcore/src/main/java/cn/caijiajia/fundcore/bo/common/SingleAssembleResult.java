package cn.caijiajia.fundcore.bo.common;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 文件单次组装结果
 *
 * @author liuchenglong
 * @date 2022/07/22/11:23
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SingleAssembleResult {

    /**
     * 文件内容中的总金额
     */
    private BigDecimal totalAmount;

    /**
     * 文件内容List
     */
    private List<String> contentList;

    /**
     * 拓展参数
     */
    private Map<String, Object> extMap;

}
