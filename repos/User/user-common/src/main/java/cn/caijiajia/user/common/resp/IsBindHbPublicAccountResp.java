package cn.caijiajia.user.common.resp;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author zhangjiwei
 * @date 2018/9/17
 */
@Getter
@Setter
public class IsBindHbPublicAccountResp {
    private boolean isBind = false;
    private boolean isFollow = false;
}
