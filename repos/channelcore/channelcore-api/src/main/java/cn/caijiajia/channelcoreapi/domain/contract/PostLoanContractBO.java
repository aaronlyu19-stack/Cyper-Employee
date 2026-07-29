package cn.caijiajia.channelcoreapi.domain.contract;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 贷后协议查询业务对象
 *
 * @author 黄士民
 * @date 2025/2/28 16:10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class PostLoanContractBO {

    /**
     * 文件桶名
     */
    private String bucket;

    /**
     * 文件路径
     */
    private String filePath;
}
