package cn.caijiajia.lendengine.service.lend.bo;

import lombok.Data;

import java.util.List;

/**
 * 轻资产路由对客话术策略结果
 *
 * @author fuxiaofei
 * at 2022/9/23 11:12 上午
 */
@Data
public class LightVtSparklingResult {

    /**
     * 拒绝原因
     */
    private String reason;

    /**
     * 拒绝结果
     */
    private List<String> resultNo;

    /**
     * refuseReason:
     * [{"bsyType":"PSBCXJ","reason_1":"暂未授信通过,头寸未过"},
     * {"bsyType":"JRFUND","reason_1":"暂未授信通过",有效期未过},]
     */
    private List<LightVtSparklingResult.ReasonInfo> refuseReason;

    @Data
    public static class ReasonInfo {

        private String bsytype;

        /**
         * 不可借款原因
         */
        private String reason_1;

    }


}
