package cn.caijiajia.payment.repository.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WechatAlertHistory {

    /**
     * 唯一的 message 作为 unique key
     */
    private String message;

    /**
     * default {@link cn.caijiajia.payment.common.constant.WechatAlertEmailStatusEnum#NOT_SENT}
     *
     * @see cn.caijiajia.payment.common.constant.WechatAlertEmailStatusEnum
     */
    private String status;

    private Long id;

    private java.sql.Timestamp createdAt;

    private java.sql.Timestamp updatedAt;

    private String createdBy;

    private String updatedBy;

    public WechatAlertHistory(String msg) {
        this.message = msg;

    }
}
