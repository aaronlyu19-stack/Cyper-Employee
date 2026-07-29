package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

import cn.caijiajia.channelcoreapi.constants.riskbizcore.RealNameAutheResultEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Objects;

/**
 * 实名认证结果
 *
 * @author liuchenglong
 * @date 2025-08-13 16:20
 */
@Data
@Accessors(chain = true)
public class AuditRealNameAuthentiResp {

    /**
     * 流水号
     **/
    private String bizSerialNo;
    /**
     * 审核结果(PASS|REJECT|AUDIT)
     **/
    private String result = RealNameAutheResultEnum.REJECT.name();
    /**
     * 身份证手机号合并md5
     **/
    private String uid;
    /**
     * 拒绝原因
     **/
    private String reason;

    /**
     * 审核中
     *
     * @return true-审核中
     */
    public boolean isAuditing() {
        return Objects.equals(RealNameAutheResultEnum.AUDIT.name(), this.getResult())
                || Objects.equals(RealNameAutheResultEnum.MANUAL.name(), this.getResult());
    }

    /**
     * 拒绝
     *
     * @return true-拒绝
     */
    public boolean isReject() {
        return RealNameAutheResultEnum.REJECT.name().equals(this.getResult());
    }
}
