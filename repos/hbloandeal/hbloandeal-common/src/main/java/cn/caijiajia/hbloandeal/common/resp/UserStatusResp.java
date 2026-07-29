package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import lombok.*;

/**
 * 用户的审核状态
 * @author gyk
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStatusResp {

    /** 用户状态 */
    private UserStatusEnum userStatus;

    /** 申请步骤 */
    private Integer applyStep;
}
