package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 系统状态表
 * Description: 系统状态表
 * Copyright: 数禾科技 Copyright(c) 2025-03-08
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "kb_system_status")
public class KbSystemStatusPo extends BasePo {
    /**
     * 机构号
     */
    private String org;
    /**
     * 系统联机服务日期
     */
    private Date businessDate;
    /**
     * 批量处理日期
     */
    private Date processDate;
    /**
     * 上一批量日期
     */
    private Date lastProcessDate;
    /**
     * 宽限时间
     */
    private Date graceTime;
    /**
     * 上次维护日期
     */
    private Date mtnDate;
}
