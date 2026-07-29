package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.enums.AccountOperationType;
import com.google.common.collect.Maps;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * 账户日志
 *
 * @author: wuqingwu
 * @create: 2025/08/21 16:14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountLogDo {
    private String accountId;

    private AccountOperationType operationType;

    private String workOrderNo;

    private String status;

    private String message;

    private AccountLogExtBo extInfo;

    private String createdBy;

    private Date createdAt;

    private Date updatedAt;

    /**
     * 扩展信息
     * @return 扩展信息
     */
    public AccountLogExtBo fetchExtInfo(){
        if(extInfo == null){
            extInfo = AccountLogExtBo.deepClone(null);
        }
        return extInfo;
    }
}
