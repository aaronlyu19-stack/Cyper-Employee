package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 签章协议查询响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HtjrSignContractResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -2790287496630627206L;

    /**
     * 协议名字
     */
    private String contractName;

    /**
     * 协议内容
     */
    private String contractContent;

    /**
     * 内容类型
     * URL	url链接（支持iframe打开）
     * HTML	html文本
     * IMG	base64
     * PDF	支持url形式或base64
     */
    private String textType;

    /**
     * 其他信息
     */
    private JSONObject other;

}
