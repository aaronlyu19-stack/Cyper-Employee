package cn.caijiajia.loancore.common.resp;

import lombok.Getter;
import lombok.Setter;

/**
 * 网关基础返回
 * @author wangzhicheng
 **/
@Getter
@Setter
public class IFundGwBaseResponse {
    private String code;

    private String msg;

    private String status;
}
