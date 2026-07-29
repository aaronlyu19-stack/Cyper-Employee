package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 合同地址响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TcfqSceneAgreeResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -1311958030693285329L;
    /**
     * 协议列表
     */
    private List<SceneAgreement> sceneAgreements;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class SceneAgreement implements Serializable {

        private static final long serialVersionUID = 8477358681289116324L;
        /**
         * 是否默认勾选
         * 1-是
         * 0-否（默认）
         */
        private Integer defaultSelect;
        /**
         * 是否强制弹出显示
         * 1-是
         * 0-否（默认）
         */
        private Integer forcePopup;
        /**
         * 合同地址
         */
        private String contractUrl;
        /**
         * 合同名称
         */
        private String title;
        /**
         * 强制弹出时间
         */
        private Long popupTime;
    }

    @Builder(builderMethodName = "tcfqSceneAgreeResponseBuilder")
    public TcfqSceneAgreeResponse(String result, String reasonCode, String reasonMsg, List<SceneAgreement> sceneAgreements) {
        super(result, reasonCode, reasonMsg);
        this.sceneAgreements = sceneAgreements;
    }
}
