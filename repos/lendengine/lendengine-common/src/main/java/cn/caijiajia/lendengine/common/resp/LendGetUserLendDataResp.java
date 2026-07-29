package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 14:11
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetUserLendDataResp extends LendengineBaseResp {
    /**
     * 可用额度
     */
    private Integer availableLimit;
    /**
     * 放款方，可能为空
     */
    private String assetBank;
    /**
     * 放款方产品,可能为空
     */
    private String assetProductId;
    /**
     * 可选分期列表，以{@link #availableLimit}的值计算得出
     */
    private List<StageBo> stageBos;
    /**
     * 分期列表
     */
    @Deprecated
    private List<Integer> stages;
    /**
     * 默认的分期
     */
    private Integer defaultStage;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     */
    private String lendAccountType;

    /**
     * 是否阻塞借款流程
     */
    private boolean blocked = false;
    /**
     * 阻塞借款提示消息
     */
    private String blockedMsg;

    /**
     * 身份信息是否已失效
     */
    private boolean idInValid = false;
    /**
     * 身份信息失效原因
     */
    private String idCardInValidReason;

    private List<LendPurpose> lendPurpose;     //借款用途

    private List<String> blockedCodes;

    private List<LendQuestion> lendQuestions;  //问卷

    private boolean useDebitCardLend;

    private String announcement;    //公告

    private String bankLoanPageText;

    private List<AssetBank> assetBanks;

    private String token;       //新流程token

    private boolean splitFlag;  //是否拆单

    /**
     * 联合贷资方assetIdList
     */
    private List<String> unionLoanAssetIdList;

    private String product;
}
