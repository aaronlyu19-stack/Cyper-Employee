package cn.caijiajia.channelcoreapi.domain.contract;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 贷前协议预览业务对象
 *
 * @author 黄士民
 * @date 2025/2/28 16:08
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class PreLoanContractPreviewBO {

    /**
     * 协议模版codeId
     */
    private List<Long> templateIdList;

    /**
     * 还呗uid
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 描述
     */
    private String msg;

    /**
     * code
     */
    private int code;
}
