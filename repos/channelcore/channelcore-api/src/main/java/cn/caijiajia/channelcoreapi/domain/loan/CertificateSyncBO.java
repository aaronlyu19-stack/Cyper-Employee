package cn.caijiajia.channelcoreapi.domain.loan;

import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 凭证同步 BO
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/19
 */
@Getter
@Setter
@ToString
public class CertificateSyncBO {

    /**
     * 用户标识
     */
    private String uid;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 放款资方
     */
    private String bank;
    /**
     * 凭证类型
     */
    private CertificateType certificateType;
    /**
     * 文件路径
     */
    private String filePath;
}
