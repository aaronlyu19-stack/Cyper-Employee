package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @author shehong
 * @date 2019/4/18
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceIdentifyPopBo {

    //面部识别前是否需要半屏弹框
    private Boolean needHalfScreenPop;

    private String failContent;

    private String failLeftButtonName;

    private String failRightButtonName;

    private String toastContent;

    private String popTitle;

    private String popContent;

    private String popImageUrl;

    private String popButtonName;
}
