package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.Account;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActualAccountResp extends LendengineBaseResp {

    private Account account;

    private String actualAccountType;
}
