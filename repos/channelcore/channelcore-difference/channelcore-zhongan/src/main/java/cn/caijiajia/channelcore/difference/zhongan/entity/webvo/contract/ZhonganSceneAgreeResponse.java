package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.contract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ZhonganSceneAgreeResponse  {

    private static final long serialVersionUID = 312121233313691100L;

    /** JSON协议数据*/
    private SceneAgreementDto sceneAgreementDto;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class SceneAgreementDto {
        /** JSON合同列表 */
        private List<ContractDto> agreementList;

        /** 是否默认勾选 1-是 0-否 */
        private Integer isDefaultSelect=0;

        /** 是否显示勾选框 1-是 0-否 */
        private Integer isShowSelect=0;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class ContractDto {
        /** 合同标题 */
        private String title;

        /** 合同链接URL */
        private String url;

        /** 是否强制弹出显示 1-是 0-否 默认0 */
        private Integer forcePopup=0;

        /** 强制弹出时间 单位秒 */
        private Long popupTime;
    }


}
