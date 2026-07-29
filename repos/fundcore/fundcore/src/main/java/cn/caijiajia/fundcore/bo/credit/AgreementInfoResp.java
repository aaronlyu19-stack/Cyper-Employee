package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgreementInfoResp implements IBaseResult {

    private StatusEnum status;
    private String retCode;
    private String retMsg;
    /**
     * 是否强制阅读
     * 0-不强制 1-强制
     */
    private String forceRead;
    /**
     * 是否需要轮询
     * 0-否 1-是
     */
    private String needQueryAgain;

    private List<JtAgreementVo> agreementList;

}
