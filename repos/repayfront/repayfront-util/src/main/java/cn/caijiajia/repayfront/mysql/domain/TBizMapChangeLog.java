package cn.caijiajia.repayfront.mysql.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 白名单变更记录表实体类
 * 对应数据库表：biz_map_change_log
 * 使用 dal-jdbc-mybatis-plus 通用 DAO
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "biz_map_change_log")
public class TBizMapChangeLog {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * biz_map的key（业务类型），如：UID_WHITE_LIST
     */
    @Column(name = "biz_map_key")
    private String bizMapKey;

    /**
     * 用户ID
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 变更类型：ADD-新增，EXPIRE-失效
     */
    @Column(name = "change_type")
    private String changeType;

    /**
     * 变更原因
     */
    @Column(name = "change_reason")
    private String changeReason;

    /**
     * 来源系统
     */
    @Column(name = "source_system")
    private String sourceSystem;

    /**
     * 操作人
     */
    @Column(name = "operator")
    private String operator;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}