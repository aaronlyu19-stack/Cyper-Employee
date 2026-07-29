package cn.caijiajia.hbloandeal.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验码后置资方配置
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostpositionAssetBo {

    /**
     * 走验码后置的资方的灰度uid前缀
     */
    private String uidPrefix;

    /**
     * 走验码后置的资方
     */
    private String assetBank;

    /**
     * 后置验码超时时间
     */
    private Integer timeOut;

}
