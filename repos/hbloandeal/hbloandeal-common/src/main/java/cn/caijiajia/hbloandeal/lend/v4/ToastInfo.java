package cn.caijiajia.hbloandeal.lend.v4;

import lombok.*;

/**
 * TOAST信息；
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToastInfo {

    /**
     * 是否是强制阻断类型
     */
    private Boolean force;

    /**
     * 是否关闭当前页
     */
    private Boolean dismissSelf;

    /**
     * 确认框相关信息
     */
    private String message;

    /**
     * 跳转链接
     */
    private String url;

    /**
     * 客户端埋点
     */
    private String trackName;

    /**
     * 弹窗标题
     */
    private String title;


    private String text;

}
