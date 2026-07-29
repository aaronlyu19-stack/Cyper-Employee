package cn.caijiajia.channelcore.difference.tcfq.entity;

import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <pre>
 * 甜橙分期请求结果体
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@Setter
public class TcfqRequest implements Serializable {
    private static final long serialVersionUID = 1067710791014818434L;

    /**
     * 请求头
     */
    @Valid
    @NotNull(message = "请求头不能为空")
    private TcfqRequestHeader header = new TcfqRequestHeader();
    /**
     * 请求体
     */
    @NotBlank(message = "请求体不能为空")
    private String body;
}
