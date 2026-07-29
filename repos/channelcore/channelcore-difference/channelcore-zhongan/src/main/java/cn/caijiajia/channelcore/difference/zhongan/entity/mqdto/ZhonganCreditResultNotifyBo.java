package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@Builder
public class ZhonganCreditResultNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 3648405618655946861L;

    /** 产品编码 */
    private String productCode;

    /** 第三方用户号 */
    private String thirdUserNo;

    /** 授信申请号 */
    private String creditApplyNo;

    /** 授信协议号 */
    private String creditContractNo;

    /** 授信状态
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

    /** 授信申请时间 */
    private String creditApplyTime;

    /** 审批结果 */
    private String approvalResult;

    /** 渠道编码 */
    private String channelNo;

    /** 授信额度 */
    private BigDecimal creditAmount;

    /** 可用额度 */
    private BigDecimal availableAmount;

    /** 额度有效期截止时间 */
    private String quotaInvalidDate;

    /** 结果描述 */
    private String resultMsg;

    /** 用户文档 */
    private UserProfile userProfile;

    public static class UserProfile{
        /**标签 1-NEW，新用户
         2-STOCK，存量用户  */
        private Integer firstCreditTag;
    }

}
