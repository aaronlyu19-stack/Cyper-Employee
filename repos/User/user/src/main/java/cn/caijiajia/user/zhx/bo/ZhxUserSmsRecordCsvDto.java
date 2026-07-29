package cn.caijiajia.user.zhx.bo;

import com.opencsv.bean.CsvBindByPosition;
import com.opencsv.bean.CsvDate;
import lombok.Data;

import java.util.Date;

/**
 * 短信记录
 */
@Data
public class ZhxUserSmsRecordCsvDto {
    /**
     * 用户ID
     */
    @CsvBindByPosition(position = 0)
    private String uid;
    /**
     * 消息ID
     */
    @CsvBindByPosition(position = 1)
    private String msgId;
    /**
     * 短信模板ID
     */
    @CsvBindByPosition(position = 2)
    private String templateCode;
    /**
     * 短信模板内容
     */
    @CsvBindByPosition(position = 3)
    private String templateContent;
    /**
     * 短信内容
     */
    @CsvBindByPosition(position = 4)
    private String content;
    /**
     * 发送时间
     */
    @CsvBindByPosition(position = 5)
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private Date sentAt;
    /**
     * 发送状态：发送成功SENT_SUCCESS，发送失败SENT_FAILED
     */
    @CsvBindByPosition(position = 6)
    private String sendStatus;
    /**
     * 触达状态：触达成功SUCCESS，触达失败FAILED
     */
    @CsvBindByPosition(position = 7)
    private String touchStatus;
    /**
     * 创建时间
     */
    @CsvBindByPosition(position = 8)
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    /**
     * 更新时间
     */
    @CsvBindByPosition(position = 9)
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
