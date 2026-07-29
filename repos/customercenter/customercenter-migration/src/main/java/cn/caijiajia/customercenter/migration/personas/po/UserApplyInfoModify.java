package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户信息修改记录表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午5:39
 */
@Getter
@Setter
@Table(name = "user_apply_info_modify")
public class UserApplyInfoModify implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Integer id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 修改来源于- 摩卡客服,还呗前台
     */
    private String modifyBy;

    /**
     * 修改之前
     */
    private String lastInfo;

    /**
     * 修改之后
     */
    private String currentInfo;

    /**
     * 经办人
     */
    private String operator;

    /**
     * 经办发起时间
     */
    private Date operateAt;

    /**
     * 复核人
     */
    private String auditor;

    /**
     * 复核确认时间
     */
    private Date auditAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}