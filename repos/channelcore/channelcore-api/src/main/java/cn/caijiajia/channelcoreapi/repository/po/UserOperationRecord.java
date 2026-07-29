package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.user.UserOperationEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 用户操作记录表
 *
 * @author wangtaotao
 * @date 2025/2/14 18:16
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "user_operation_record")
public class UserOperationRecord {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 操作流水号
     */
    @Column(name = "biz_serial")
    private String bizSerial;

    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 操作类型
     */
    @Column(name = "operation_type")
    private UserOperationEnum operationType;

    /**
     * 操作信息
     */
    @Column(name = "operation_info")
    private String operationInfo;

    /**
     * 响应码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 响应信息
     */
    @Column(name = "message")
    private String message;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
