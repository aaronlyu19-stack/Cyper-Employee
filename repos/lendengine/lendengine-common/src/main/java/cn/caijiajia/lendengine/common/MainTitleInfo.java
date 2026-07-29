package cn.caijiajia.lendengine.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 黄昊
 * @date 2024/6/11 10:53 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MainTitleInfo {

    private Integer type;

    private String content;
}
