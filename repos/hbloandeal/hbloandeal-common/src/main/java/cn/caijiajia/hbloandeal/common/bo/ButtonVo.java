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
public class ButtonVo {

    /**按钮描述*/
    private String buttonDesc;

    /**按钮跳转路径*/
    private String buttonUrl;

    /**按钮是否可用*/
    private Boolean disabled;
}
