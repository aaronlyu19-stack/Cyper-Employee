package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;

/**
 * <pre>
 * 信贷账户映射表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "account_mapping")
public class AccountMappingEntity extends BaseEntity {
    @Basic
    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;
    @Basic
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;

}
