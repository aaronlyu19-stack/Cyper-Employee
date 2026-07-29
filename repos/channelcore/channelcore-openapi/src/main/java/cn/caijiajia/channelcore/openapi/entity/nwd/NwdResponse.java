package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * 你我贷响应对象
 * @param <T> 响应数据对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdResponse<T> implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -6033058157293789993L;
    /**
     * 响应码
     */
    private Integer code;
    /**
     * 详情
     */
    private String message;
    /**
     * 业务数据
     */
    private T payload;

}
