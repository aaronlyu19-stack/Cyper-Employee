package cn.caijiajia.payment.form;


import javax.validation.constraints.NotBlank;

/**
 *
 * Created by Panyuanyuan on 2017/9/25.
 */
public class TransMessageForm {

    private Integer id;

    /** 渠道 */
    private String channel;

    /** 渠道返回信息 */
    private String channelMessage;

    /** 返回话术 */
    @NotBlank
    private String selfMessage;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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
}
