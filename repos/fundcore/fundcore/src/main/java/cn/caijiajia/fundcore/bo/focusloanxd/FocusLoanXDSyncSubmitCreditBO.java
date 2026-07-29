package cn.caijiajia.fundcore.bo.focusloanxd;

import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;

/**
 * 小贷同步流程请求BO
 *
 * @author huchen
 * @date 2025/02/24
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class FocusLoanXDSyncSubmitCreditBO {

    private CreditForm creditForm;

    private Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple;

    private Map<String, Object> facts = new HashMap<>();

    private LendTransBo lendTransBo;

    private CreditPortraitWithBLOBs creditPortrait;

    private CreditInfo creditInfo;


}
