package cn.caijiajia.repayengine.service.configuration.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * fundcore标准业务灰度-验码后置资方配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2026/3/12
 */
@Getter
@Setter
public class PostpositionAssetBo {

    /**
     * 灰度uid前缀，多个逗号分隔，"ALL"表示全量，空表示不开启
     */
    private String uidPrefix;

    /**
     * 资方编码
     */
    private String assetBank;

    /**
     * 后置验码超时时间（秒）
     */
    private Integer timeOut;
}