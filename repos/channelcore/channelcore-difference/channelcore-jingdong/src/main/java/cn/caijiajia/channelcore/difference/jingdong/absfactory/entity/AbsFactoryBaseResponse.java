package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;

/**
 * 业务响应体实体类，用于封装业务响应的相关信息。
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AbsFactoryBaseResponse implements Serializable {

    private static final long serialVersionUID = 1848432419683891825L;
    /**
     * 返回码，用于标识业务请求的处理结果状态。
     * 该参数为必传项，用于后续业务逻辑判断。
     */
    private String code;

    /**
     * 返回码描述，对返回码的含义进行详细说明。
     * 该参数为必传项，方便开发者理解业务请求的处理结果。
     */
    private String msg;

    /**
     * 业务响应内容，以密文形式存在。
     * 该内容包含具体的业务响应信息，在响应中是必填的。
     */
    private String bizContent;
}