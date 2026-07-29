package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;

/**
 * 请求体实体类，用于封装向京东侧发起请求时所需的相关信息。
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AbsFactoryBaseRequest implements Serializable {

    private static final long serialVersionUID = -372708357581926859L;
    /**
     * 机构编号，由京东侧分配。
     * 该编号用于标识发起请求的机构，是请求中的必要信息。
     */
    private String orgCode;

    /**
     * 项目编号，由京东侧分配。
     * 该编号用于标识具体的项目，在请求中为必填项。
     */
    private String proNo;

    /**
     * 请求时间，即发起请求时的时间。
     * 时间格式必须为 yyyy-MM-dd HH:mm:ss，是请求的必要参数之一。
     */
    private String timestamp;

    /**
     * 业务请求内容，以密文形式存在。
     * 该内容包含具体的业务请求信息，在请求中是必填的。
     */
    private String bizContent;
}