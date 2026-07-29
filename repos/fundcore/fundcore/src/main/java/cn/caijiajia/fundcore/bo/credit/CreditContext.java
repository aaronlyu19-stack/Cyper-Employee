package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import lombok.*;

/**
 * Created by huangshimin on 2024/1/12.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditContext {

    /**
     * 资方
     */
    private String fund;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * uid
     */
    private String uid;

    /**
     * 授信放款交易数据
     */
    private LendTransBo lendTransBo;

    private NotifyCreditChangeDto notifyCreditChangeDto;

    private CreditInfoWithBLOBs creditInfo;

    private boolean needUpdateCreditInfoSnapshot;
}
