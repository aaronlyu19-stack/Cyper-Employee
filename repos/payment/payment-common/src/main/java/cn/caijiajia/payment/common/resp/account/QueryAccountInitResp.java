package cn.caijiajia.payment.common.resp.account;

import cn.caijiajia.payment.common.resp.paymgr.account.AccountVo;
import lombok.*;

import java.util.List;

/**
 * 账户管理页初始化信息
 *
 * @author: wuqingwu
 * @create: 2025/05/16 14:11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAccountInitResp {
    private List<AccountVo> accountVoList;
    private List<KeyValueVo> accountRoleList;
    private List<KeyValueVo> accountEnabledList;
    private List<KeyValueVo> transTypeList;

    /**
     * 字段及描述
     */
    @Setter
    @Getter
    @Builder
    public static class KeyValueVo {
        /**
         * 属性key
         */
        private String code;

        /**
         * 描述
         */
        private String desc;
    }

}
