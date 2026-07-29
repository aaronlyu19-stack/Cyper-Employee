package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 审核状态
 *  0:进件成功;
 *  300201:查询进件结果异常;
 *  300202:有一笔进件申请进行中
 *  300203:进件失败(额度审批失败)
 *  300204:进件审批中
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdCreditStatus {
    /**
     * 审批通过
     */
    PASS(0,"授信通过"),
    /**
     * 查询进件结果异常
     */
    QUERY_ERROR(300201,"查询进件结果异常"),
    /**
     * 授信审核中
     */
    AUDITING(300204,"进件审批中"),
    /**
     * 审批不通过
     */
    REFUSE(300203,"进件失败(额度审批失败)");

    private final Integer code;
    private final String msg;
}
