package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

/**
 * 签约号同步结果
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 4:09 下午
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractNoSyncResponse implements IBaseResult {

    /**
     * 授信申请成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 是否需要查询
     */
    private Boolean needQuery;
}
