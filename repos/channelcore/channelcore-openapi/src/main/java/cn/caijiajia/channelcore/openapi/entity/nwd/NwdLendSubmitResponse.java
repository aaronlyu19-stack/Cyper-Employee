package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 你我贷借款提交响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdLendSubmitResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -4663133787785430013L;
    /**
     * 业务响应码
     */
    private Integer status;

    /**
     * 首复贷标签 0：首贷 1：复贷
     */
    private Integer loanStatus;

}
