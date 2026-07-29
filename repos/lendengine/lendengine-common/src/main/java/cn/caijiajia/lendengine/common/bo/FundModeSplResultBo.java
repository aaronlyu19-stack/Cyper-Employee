package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.common.bo
 * @BelongsProject: lendengine-boot
 * @Description：断直连，资方打标结果bo
 * @date 3/15/23 2:21 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundModeSplResultBo {

    /**
     * 推荐资方
     */
    private String recommendAssetId;

    private List<FundTagResult> fundTagResults;

    /**
     * 资金包标签
     */
    public static class FundTagResult {

        /**
         * 断直连资方
         */
        private String cutLineAssetId;

        /**
         * 是否走断直连
         */
        private Boolean cutLine;

        /**
         * 资方标签
         */
        private String fundTags;

        public String getCutLineAssetId() {
            return cutLineAssetId;
        }

        public void setCutLineAssetId(String cutLineAssetId) {
            this.cutLineAssetId = cutLineAssetId;
        }

        public Boolean getCutLine() {
            return cutLine;
        }

        public void setCutLine(Boolean cutLine) {
            this.cutLine = cutLine;
        }

        public String getFundTags() {
            return fundTags;
        }

        public void setFundTags(String fundTags) {
            this.fundTags = fundTags;
        }
    }

}
