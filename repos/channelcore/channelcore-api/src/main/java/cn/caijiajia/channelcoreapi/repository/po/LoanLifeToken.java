package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 交易生命周期日志表
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "loan_life_token")
public class LoanLifeToken {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 流程流水
     */
    @Column(name = "loan_life_token")
    private String loanLifeToken;

    /**
     * 业务流水
     */
    @Column(name = "biz_serial")
    private String bizSerial;

    /**
     * 场景
     */
    @Column(name = "biz_code")
    private String bizCode;

    /**
     * 开始节点
     */
    @Column(name = "start_node")
    private String startNode;

    /**
     * 开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 扩展信息
     */
    @Column(name = "ext_info")
    private String extInfo;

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