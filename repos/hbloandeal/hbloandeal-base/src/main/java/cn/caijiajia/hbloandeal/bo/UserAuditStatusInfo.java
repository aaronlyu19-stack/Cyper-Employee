package cn.caijiajia.hbloandeal.bo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * Created by zhangzhiwei on 17/2/16.
 */
@Setter
@Getter
public class UserAuditStatusInfo {
    private String uid;
    private String applyStep;
    private String auditStatus;
    private String dsApplyStatus;
    private Date auditFinishAt;
    private String applyRoute;
}
