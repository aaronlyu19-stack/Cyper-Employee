package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 借款试算页进度组件
 *
 * @author hh～～
 * @date 2022/2/25 下午7:02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageCompletionRatioComponent extends ComponentBaseInfo {

    private LendTrialPageCompletionRatioComponentData componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageCompletionRatioComponentData {

        /**
         * 借款完成进度描述话术
         */
        private String compleTionDesc;

        /**
         * 借款完成进度 前端渲染样式
         */
        private String ratio;
    }

}
