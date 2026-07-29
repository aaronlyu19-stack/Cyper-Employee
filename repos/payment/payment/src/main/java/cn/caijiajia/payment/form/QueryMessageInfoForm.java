package cn.caijiajia.payment.form;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * Created by LiLinZhi
 * Date: 17/9/28
 * Time: 下午12:00
 * Version: 1.0
 */
public class QueryMessageInfoForm extends PageInfoForm {

    private String channel;
    private String channelMessage;
    private String selfMessage;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date addDate;

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getChannelMessage() {
        return channelMessage;
    }

    public void setChannelMessage(String channelMessage) {
        this.channelMessage = channelMessage;
    }

    public String getSelfMessage() {
        return selfMessage;
    }

    public void setSelfMessage(String selfMessage) {
        this.selfMessage = selfMessage;
    }

    public Date getAddDate() {
        return addDate;
    }

    public void setAddDate(Date addDate) {
        this.addDate = addDate;
    }
}
