package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 你我贷响应类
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
public class NwdBizResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -3337101458530236343L;
    /**
     * 业务响应码
     */
    private Integer bizCode;
    /**
     * 详情
     */
    private String desc;

}
