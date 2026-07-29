package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2021/09/18 下午4:11
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupportCardListResultBo implements IBaseResult {

    /**
     * 可用银行卡列表
     */
    private List<SupportCardInfoBo> usableBanks;

    private StatusEnum status;
    private String retCode;
    private String retMsg;
}
