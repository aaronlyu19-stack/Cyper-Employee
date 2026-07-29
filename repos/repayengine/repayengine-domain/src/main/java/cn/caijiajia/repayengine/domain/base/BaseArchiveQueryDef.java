package cn.caijiajia.repayengine.domain.base;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 支持归档查询路由的分页 Def 基类。
 *
 * REQ-34526 RE大表治理引入：需要冷热数据路由的查询 Def 继承本类，
 * 其他通用分页查询仍继承 {@link BasePagingWithTimeDef}。
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class BaseArchiveQueryDef extends BasePagingWithTimeDef {

    /**
     * 是否查询归档数据，默认 false。
     * - false：仅查热数据（MySQL）
     * - true：按时间范围路由到冷数据或冷热聚合
     */
    private Boolean queryArchivedData;

    /**
     * 用户标识，归档数据查询必传（分区裁剪）
     */
    private String uid;
}