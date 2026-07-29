package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * 还享花app公告栏
 * @author gyk
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnnouncementBo {

    /**文案*/
    private String text;

    /**跳转路径*/
    private String url;

    /**颜色*/
    private String color;
}
