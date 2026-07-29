package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import java.util.Date;

/**
 * @author zfl
 * @date 2025/3/10 17:21
 */
@Getter
@Setter
public class BasePo{
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private String createdBy = "SYS_AUTO";
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 更新人
     */
    private String updatedBy = "SYS_AUTO";
    /**
     * 乐观锁版本号
     */
    private Integer jpaVersion;
}
