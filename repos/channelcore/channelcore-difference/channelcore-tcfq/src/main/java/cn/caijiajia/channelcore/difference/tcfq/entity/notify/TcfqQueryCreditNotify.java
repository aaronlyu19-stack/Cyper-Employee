package cn.caijiajia.channelcore.difference.tcfq.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 授信结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
public class TcfqQueryCreditNotify extends RestFulRequestBody {

    private static final long serialVersionUID = 5859674851752967992L;
    /**
     * 操作结果
     * 01：成功，
     * 02：失败
     **/
    private String success;
    /**
     * 授信返回码
     * 授信失败时必填
     **/
    private String creditResult;
    /**
     * 错误描述
     * 授信失败时必填
     **/
    private String creditResultDesc;
    /**
     * 申请请求流水号
     */
    private String creditReqNo;
    /**
     * 授信额度
     * 以分为单位，精确到分
     * 授信成功时必填
     */
    private String creditAmount;
    /**
     * 授信到期日（yyyy-MM-dd HH:mm:ss）
     * 授信成功时必填
     */
    private String creditExpireDate;
    /**
     * 授信开始日
     * 授信成功时必填
     */
    private String creditEffectiveDate;

}
