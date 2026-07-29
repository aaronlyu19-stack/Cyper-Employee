package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountExtBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountCategory;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.Indicator;
import lombok.*;

import java.util.Date;

/**
 * 账户信息
 *
 * @author: wuqingwu
 * @create: 2025/05/07 11:49
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountDo {

    private String accountId;

    private String accountSubject;

    private AccountRole accountRole;

    private PayChannelEnum accountChannel;

    private String accountName;

    private String channelAccountNo;

    private String channelMemberNo;

    private AccountStatus accountStatus;

    private String statusDesc;

    private Indicator accountEnabled;

    private String mainAccountId;

    /**
     * 是否主账户
     */
    private Indicator mainAccount;

    private String workOrderNo;

    private String outBizSerial;

    private String remark;

    private Date openDate;

    private Date cancelDate;

    private AccountExtBo extInfo;

    private Date createdAt;

    private String createdBy;

    private Date updatedAt;

    private String updatedBy;

    /**
     * 扩展信息
     * @return 扩展信息
     */
    public AccountExtBo fetchExtInfo(){
        if(extInfo == null){
            extInfo = AccountExtBo.deepClone(null);
        }
        return extInfo;
    }

}
