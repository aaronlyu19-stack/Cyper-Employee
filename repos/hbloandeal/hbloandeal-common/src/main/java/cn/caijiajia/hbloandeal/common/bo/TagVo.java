package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * 标签
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagVo {

    /**标签颜色*/
    private String color;

    /**标签内容*/
    private String content;
}
