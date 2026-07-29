package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.CardOperationEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 卡信息操作记录表
 *
 * @author 黄士民
 * @date 2025/2/14 18:16
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "card_operation_record")
public class CardOperationRecord {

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
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 还呗用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 银行卡号
     */
    @Column(name = "bank_card_no")
    private String bankCardNo;

    /**
     * 卡ID
     */
    @Column(name = "card_id")
    private String cardId;

    /**
     * 操作类型
     * DELETE：解绑卡
     * SET_LEND_DEFAULT：设置借款默认卡
     * SET_REPAY_DEFAULT：设置还款默认卡
     *
     */
    @Column(name = "operation_type")
    private CardOperationEnum operationType;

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
