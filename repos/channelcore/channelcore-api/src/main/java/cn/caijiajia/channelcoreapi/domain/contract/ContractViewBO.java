package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 协议预览对此昂
 *
 * @author 黄士民
 * @date 2025/3/3 21:08
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractViewBO extends BaseBO {

    /**
     * 标题
     */
    private String pageTitle;

    /**
     * 协议内容
     */
    private String contractText;

    /**
     * 协议内容-图片base64编码
     */
    private List<String> base64Images;
}
