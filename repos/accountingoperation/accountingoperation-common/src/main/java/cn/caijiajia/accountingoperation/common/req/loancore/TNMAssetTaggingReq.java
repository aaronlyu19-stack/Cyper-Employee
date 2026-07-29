package cn.caijiajia.accountingoperation.common.req.loancore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TNMAssetTaggingReq {

    /**
     * 借据号
     */
    @NotNull(message = "借据号不能为空")
    @JsonProperty
    private String billNo;

    @NotNull(message = "打标批次号不能为空")
    @JsonProperty
    private String batchNo;


    /**
     * 资产打标列表
     */
    @NotNull(message = "资产打标列表不能为空")
    @JsonProperty
    private List<AssetTagging> assetTaggingList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssetTagging{
        /**
         * 期供ID
         */
        @NotNull(message = "期供ID不能为空")
        @JsonProperty
        private String termId;
        /**
         * 标签种类
         */
        @NotNull(message = "标签种类不能为空")
        @JsonProperty
        private String tagKind;
        /**
         * 标签类型
         */
        @NotNull(message = "标签类型不能为空")
        @JsonProperty
        private String tagType;
        /**
         * 打标时间
         */
        @NotNull(message = "打标时间不能为空")
        @JsonProperty
        private Date tagTime;
        /**
         * 标签内容
         */
        @JsonProperty
        private String tagContent;
    }



}