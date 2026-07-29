package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SceneAgreeResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 312121233313691100L;

    /** JSON协议数据*/
    private List<SceneAgreementDto> sceneAgreementDtos;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class SceneAgreementDto {
        /** JSON协议数据*/
        private SceneAgreement sceneAgreement;
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class SceneAgreement {
        /** JSON合同列表 */
        private List<ContractDto> agreementList;

        /** 是否默认勾选 1-是 0-否 */
        private Integer isDefaultSelect=0;

        /** 是否显示勾选框 1-是 0-否 */
        private Integer isShowSelect=0;

        /** 协议环节 */
        private String scene;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class ContractDto {

        /** 合同code  */
        private String code;

        /** 合同标题 */
        private String title;

        /** 合同链接URL */
        private String url;

        /** 是否强制弹出显示 1-是 0-否 默认0 */
        private Integer forcePopup=0;

        /** 强制弹出时间 单位秒 */
        private Long popupTime;

        private String contractId;

        private String ids;
    }
}
