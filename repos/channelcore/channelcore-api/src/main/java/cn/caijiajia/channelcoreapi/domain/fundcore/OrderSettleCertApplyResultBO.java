package cn.caijiajia.channelcoreapi.domain.fundcore;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 结清证明申请结果业务对象
 *
 * @author liuchenglong
 * @date 2025-09-01 11:04
 */
@Data
@Accessors(chain = true)
public class OrderSettleCertApplyResultBO {

    /**
     * 响应码
     */
    private String retCode;
    /**
     * 响应信息
     */
    private String retMsg;
    /**
     * 结果
     */
    private String result;
    /**
     * 结清证明s3
     */
    private String s3Bucket;
    /**
     * 结清证明s3路径
     */
    private String s3Path;
}
