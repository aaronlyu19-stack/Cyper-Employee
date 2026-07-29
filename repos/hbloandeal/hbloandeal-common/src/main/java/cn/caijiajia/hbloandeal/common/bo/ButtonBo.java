package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * @author shehong
 * @date 2020-03-08
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ButtonBo {

    /**按钮描述*/
    private String text;

    /**按钮跳转路径*/
    private String url;

}
