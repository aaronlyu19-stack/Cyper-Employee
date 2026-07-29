package cn.caijiajia.lendengine.lendapply.service.risk.dto;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * @author limingliang
 */
@Data
public class LendReAuditParamDto {

    /**
     * 失败资方列表
     */
    private List<FailAssetBank> failAssetList;

    /**
     * 担保机构全称
     */
    private String guaranteeCompany;

    public void addFailAsset(FailAssetBank failAssetBank) {
        fetchFailAssetList().add(failAssetBank);
    }

    private List<FailAssetBank> fetchFailAssetList() {
        if (failAssetList == null) {
            failAssetList = Lists.newArrayList();
        }
        return failAssetList;
    }

    @Data
    public static class FailAssetBank {

        /**
         * 资方
         */
        private String assetBank;

        /**
         * 资方原始失败原因
         */
        private String failMsg;
    }
}
