package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

@Data
public class ChannelInfoResponse extends DefaultResponseBody  {
    private static final long serialVersionUID = 1295611546192335911L;

    /**一级渠道code */
    private Object channelLv1;

    /**二级渠道code */
    private Object channelLv2;

    /**二级渠道name */
    private Object channelLv2Name;
}
