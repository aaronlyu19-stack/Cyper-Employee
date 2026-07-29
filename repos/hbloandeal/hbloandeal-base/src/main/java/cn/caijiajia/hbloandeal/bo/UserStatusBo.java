package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午6:56 2018/5/4
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusBo {

    /** 用户状态 */
    private UserStatusEnum userStatus;

    /** 申请步骤 */
    private Integer applyStep;
}
