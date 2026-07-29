package cn.caijiajia.channelcoreapi.integration.paymentengine;

import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * <pre>
 * 调用PaymentEngine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IPaymentEngineDelegator extends IDelegator {

    /**
     * 银行卡绑定申请
     *
     * @param bindCardBO 银行卡绑定申请请求
     * @return BindCardBO
     */
    BindCardSubmitBO tryBindCard(BindCardBO bindCardBO);

    /**
     * 银行卡绑定校验
     *
     * @param bindCardConfirmBO 银行卡绑定校验请求
     * @return BindCardBO
     */
    BindCardConfirmSubmitBO confirmBindCard(BindCardConfirmBO bindCardConfirmBO);

    /**
     * 银行卡无码绑卡
     *
     * @param bindCardConfirmBO 确认绑卡请求对象，包含绑卡所需的信息
     * @return BindCardBO
     */
    BindCardConfirmSubmitBO confirmNoCodeBindCard(BindCardConfirmBO bindCardConfirmBO);

    /**
     * 设置默认卡
     *
     * @param bindDefaultDebitCardBO 设置默认卡请求
     * @return BaseBindCardSubmitBO
     */
    BaseBindCardSubmitBO bindDefaultCard(BindDefaultDebitCardBO bindDefaultDebitCardBO);

    /**
     * 查询支持的银行卡列表
     *
     * @param assetBank 资方
     * @param assetId   资金包
     * @return List<SupportBankBO>
     */
    List<SupportBankBO> getBankList(String assetBank, String assetId);

    /**
     * 解绑卡
     *
     * @param unBindCardBO 解绑卡请求
     * @return BaseBindCardSubmitBO
     */
    BaseBindCardSubmitBO unBindCard(UnBindCardBO unBindCardBO);

    /**
     * 查询银行卡和资金包签约支付通道明细
     *
     * @param uid     uid
     * @param cardNo  卡号
     * @param bank    资方
     * @param assetId 资金包
     * @return 银行卡和资金包签约支付通道明细
     */
    CardContractChannelBO queryContractChannel(String uid, String cardNo, String bank, String assetId);

    /**
     * 查询绑卡记录
     *
     * @param queryBindCardTransBO 请求对象
     * @return 绑卡记录
     */
    List<BindCardTransBO> queryBindCardTrans(QueryBindCardTransBO queryBindCardTransBO);

    /**
     * 无码绑卡
     *
     * @param syncCardDataBO 参数对象
     * @return 卡id
     */
    String syncCardData(SyncCardDataBO syncCardDataBO);

    /**
     * 发起协议签约
     * 无uid
     *
     * @param bindCardBO 银行卡绑定申请请求
     * @return 协议签约响应
     */
    BindCardSubmitBO trySignContract(BindCardBO bindCardBO);

    /**
     * 确认协议签约
     * 无uid
     *
     * @param bindCardConfirmBO 银行卡绑定校验请求
     * @return 确认协议签约响应
     */
    BindCardConfirmSubmitBO confirmSignContract(BindCardConfirmBO bindCardConfirmBO);

    /**
     * 更新签约卡
     *
     * @param refreshSignCardBO 刷新签约银行卡请求
     * @return 刷新签约银行卡响应
     */
    RefreshSignCardResultBO refreshSignCard(RefreshSignCardBO refreshSignCardBO);
}
