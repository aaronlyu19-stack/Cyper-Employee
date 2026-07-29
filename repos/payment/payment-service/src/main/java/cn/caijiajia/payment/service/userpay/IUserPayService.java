package cn.caijiajia.payment.service.userpay;


import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.*;
import cn.caijiajia.payment.domain.bo.withdraw.UserPayCollectionAccountWithdrawInput;
import cn.caijiajia.payment.domain.bo.withdraw.UserPayCollectionAccountWithdrawOutput;

import java.util.List;

/**
 * 代收交易服务
 *
 * @date 2021-09-01 21:05
 */
public interface IUserPayService {

    GetUserPayToolInfoOutput getUserPayToolInfo(GetUserPayToolInfoInput getUserPayToolInfoInput);

    /**
     * 代收预提交，按需重写，非所有场景都需要
     *
     * @param preUserPayBo
     * @return
     */
    PreUserPayResultBo preApply(PreUserPayBo preUserPayBo);

    /**
     * 代收申请
     *
     * @param userPaySubmitBo
     * @return
     */
    UserPaySubmitResultBo apply(UserPaySubmitBo userPaySubmitBo);

    /**
     * 单渠道执行代收申请
     *
     * @param userPayChannelSubmitBo
     * @return
     */
    UserPayChannelSubmitResultBo applyChannel(UserPayChannelSubmitBo userPayChannelSubmitBo);

    /**
     * 分账
     *
     * @param ledgerAccountInput
     * @return
     */
    LedgerAccountOut ledgerAccount(LedgerAccountInput ledgerAccountInput);

    /**
     * 代收结果查询
     * 
     * @param userPayQueryBo
     * @return
     * 待废弃，后续统一是使用 resultQueryV2
     */
    @Deprecated
    UserPayQueryResultBo resultQuery(UserPayQueryBo userPayQueryBo);

    /**
     * 代收结果查询
     *
     * @param userPayQueryBo
     * @return
     */
    UserPayQueryResultBo resultQueryV2(UserPayQueryBo userPayQueryBo);

    /**
     * 从渠道方查询交易结果
     *
     * @param userPayQueryBo
     * @return
     */
    UserPayTransDetailBo resultQueryCurrentChannel(UserPayQueryBo userPayQueryBo);

    /**
     * 代收结果回调
     *
     * @param userPayCallBackRequest
     * @return
     */
    UserPayCallBackReponse resultCallBack(UserPayCallBackRequest userPayCallBackRequest);

    /**
     * 代收关单
     *
     * @param unknownTransLogInfo
     * @return
     */
    UserPayCloseTradeResultBo closeTrade(TransLogInfo unknownTransLogInfo);

    /**
     * 新代收逻辑开关
     * 渠道 + merchId + uid
     *
     * @return
     */
    boolean userPayV2Switch(ThirdPartyChannel realChannel, String uid);

    /**
     * 异步分账
     *
     * @param ledgerAccountInput
     * @return
     */
    LedgerAccountOut ledgerAccountAsync(LedgerAccountInput ledgerAccountInput);

    /**
     * 分账结果查询
     *
     * @param ledgerAccountResultQueryInput
     * @return
     */
    LedgerAccountResultQueryOut ledgerAccountResultQuery(LedgerAccountResultQueryInput ledgerAccountResultQueryInput);

    /**
     * 代收收款账户提现
     *
     * @param userPayCollectionAccountWithdrawInput
     * @return
     */
    UserPayCollectionAccountWithdrawOutput userPayCollectionAccountWithdraw(UserPayCollectionAccountWithdrawInput userPayCollectionAccountWithdrawInput);

    /**
     * 苏商清分提现
     *
     * @param payChannelEnum 渠道编码
     * @param accountRoles   账户类型
     */
    void smbAccountWithdraw(PayChannelEnum payChannelEnum, List<AccountRole> accountRoles);

}
