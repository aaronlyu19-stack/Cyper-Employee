package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ZhonganQueryCreditResponse {
    private static final long serialVersionUID = 38501538437814289L;

    /**授信申请号 */
    private String outerCreditApplyNo;

    /**授信协议号 */
    private String creditContractNo;

    /**授信状态
     * 0	初始化
     * 1	处理中
     * 2	失败
     * 3	成功
     * 4	支用中
     * 5	已支用
     * 6	已撤销
     * 7	失效
     * 8	待验证
     *
     * */
    private String status;

    /**授信申请时间 */
    private String creditApplyTime;

    /**结果码 */
    private String resultCode;

    /**授信结果 */
    private String resultMsg;

    /**审批结果信息 */
    private String outterMessage;

    /**授信额度 */
    private BigDecimal creditAmount;

    /**可用额度 */
    private BigDecimal availableAmount;

    /**额度有效期截止时间 */
    private String amountInvalidDate;

    /**用户文档 */
    private UserProfile userProfile;


    /**
     *用户文档
     **/
    @Data
    public static class UserProfile {
        /**标签
         *
         * 1-NEW，新用户
         * 2-STOCK，存量用户
         *
         * */
        private Integer firstCreditTag;
    }


}
