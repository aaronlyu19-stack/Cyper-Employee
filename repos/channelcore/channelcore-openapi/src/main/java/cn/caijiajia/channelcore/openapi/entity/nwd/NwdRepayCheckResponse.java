package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 你我贷RepayCheckResponse
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NwdRepayCheckResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -1197663913297064099L;

    /**
     * 当前是否可以还款
     */
    private Integer blackTime;
    /**
     * 不可还款原因描述
     */
    private String desc;
}
