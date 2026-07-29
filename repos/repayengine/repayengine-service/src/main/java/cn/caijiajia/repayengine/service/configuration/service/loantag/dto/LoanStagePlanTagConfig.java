package cn.caijiajia.repayengine.service.configuration.service.loantag.dto;

import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 输入项完全匹配param时，输出export值
 *
 * @author liMingLiang
 * @date 2020/5/28
 */
@Data
public class LoanStagePlanTagConfig {

    private List<TagConfig> tagConfigList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TagConfig {

        /**
         * 序号
         */
        private int seq;

        /**
         * 计算参数
         */
        private Param param;

        /**
         * 导出值
         */
        private Export export;

        public Param fetchParam() {
            if (param == null) {
                param = Param.builder()
                        .assetBankSet(Sets.newHashSet())
                        .tagSet(Sets.newHashSet())
                        .build();
            }
            return param;
        }

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Param {

        /**
         * 标签集合
         */
        private Set<String> tagSet;

        /**
         * 资方集合
         */
        private Set<String> assetBankSet;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Export {

        /**
         * payment扣款bizCode标记
         */
        private String bizCodeFlag;

        /**
         * 清分标记
         */
        private String splitAmountFlag;
    }

}
