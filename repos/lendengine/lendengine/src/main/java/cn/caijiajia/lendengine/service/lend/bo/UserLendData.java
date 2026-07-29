package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.LendQuestion;
import cn.caijiajia.lendengine.common.bo.ReRouteParam;
import cn.caijiajia.lendengine.constant.LendAccountTypeCode;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.*;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 12:33
 * @Description:
 */
@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserLendData {

    private boolean blocked = false;
    private boolean idInValid = false;
    private Integer availableLimit;
    private Integer assetAvailableLimit;
    private List<StageDom> stageList;
    private BankEnum bankEnum;
    private String assetBank;
    private String assetProductId;
    private List<LendPurpose> lendPurpose;     //借款用途
    private Boolean useDebitCardLend;

    private List<LendQuestion> loanQuestions;  //问卷
    private String announcement;    //公告
    private String bankLoanPageText;
    private List<String> blockedCodes;
    private String blockedMsg;
    /**
     * 身份信息失效原因
     */
    private String idCardInValidReason;

    private LendAccountTypeCode lendAccType;
    private String accountType;

    private List<AssetBank> assetBanks;

    private boolean splitFlag;

    private String token;

    /**
     * 联合贷资方assetIdList
     */
    private List<String> unionLoanAssetIdList;

    private String product;
}
