package cn.caijiajia.payment.service.signcontract;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoInput;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.HisSuccessContractInvalidInput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.ReContractSignInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindOnput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackOutput;
import cn.caijiajia.payment.domain.bo.signcontract.SyncSignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.SyncSignContractResultOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

import java.util.List;

/**
 * 协议签约服务
 *
 * @date 2021-12-23 17:21
 */
public interface ISignContractService {

    /**
     * 根据uid，卡号列表，查某个状态签约记录
     *
     * @param uid    用户uid信息
     * @param cardNo 卡号
     * @return 成功状态协议签约记录
     */
    List<SignContractInfoBo> listHbLastUidCardNoSuccess(String uid, String cardNo);

    /**
     * 根据uid，卡号列表，查某个状态签约记录
     * @param uid
     * @param cardNoList
     * @param statusEnum
     * @return
     */
    List<SignContractInfoBo> listUidCardNoStatus(String uid, List<String> cardNoList, TransResultStatus statusEnum);


    /**
     * 根据uid 卡号列表，查某个状态签约记录
     *
     * @param querySignContractInfoInput
     * @return
     */
    List<SignContractInfoOutput> list(QuerySignContractInfoInput querySignContractInfoInput);

    /**
     * 查询签约记录
     *
     * @param entityTypeEnum 主体
     * @param uid 用户id
     * @param cardNo 卡号可选
     * @param thirdPartyChannel 支付渠道
     * @param statusEnum 签约状态
     * @return 签约记录
     */
    SignContractInfoBo getUidCardNoChannelStatus(EntityTypeEnum entityTypeEnum, String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum);

    /**
     * 生成协议签约协议号
     *
     * @param generateContractNoInput
     * @return
     */
    GenerateContractNoOutput generateContractNo(GenerateContractNoInput generateContractNoInput);

    /**
     * SDK 预签约
     *  落 INIT payment_trans 及 trans_log
     *  落签约结果查询 event
     * @param signContractInput
     * @return
     */
    SignContractResultBo sdkPreSignContract(SignContractInput signContractInput);

    /**
     * 签约结果查询
     *
     * @param querySignContractResultInput
     * @return
     */
    SignContractResultBo resultQuery(QuerySignContractResultInput querySignContractResultInput);

    /**
     * 从支付渠道查询签约结果
     *
     * @param querySignContractResultInput
     * @return
     */
    SignContractResultBo resultQueryChannel(QuerySignContractResultInput querySignContractResultInput, boolean needRefreshSignContractInfo);

    /**
     * 结果回调处理
     *
     * @param signContractResultCallBackInput
     * @return
     */
    SignContractResultCallBackOutput resultCallBack(SignContractResultCallBackInput signContractResultCallBackInput);

    /**
     * 从支付渠道同步签约状态
     *
     * @param syncSignContractResultInput
     * @return
     */
    SyncSignContractResultOutput syncSignResult(SyncSignContractResultInput syncSignContractResultInput);

    /**
     * 根据四要素信息从支付机构查询协议签约信息
     *
     * @param signContractFindInput
     * @return
     */
    SignContractFindOnput find(SignContractFindInput signContractFindInput);

    /**
     * 添加协议签约重新签约标记
     *
     * 是否重新签约，策略会根据扣款失败原因返回是否需要重新签约标记
     * 1.参数校验
     * 2.重新签约策略
     * 3.重新签约，更新协议签约记录对应重新签约标记
     *
     * @param reContractSignInput 重新签约
     */
    void addReContractSignFlag(ReContractSignInput reContractSignInput);

    /**
     * 历史成功签约记录失效
     * 用于解决同卡同渠道无用SUCCESS协议签约记录积压问题
     *
     * @param hisSuccessContractInvalidInput 当前签约成功记录信息
     * @return 刷新结果
     */
    int hisSuccessContractInvalid(HisSuccessContractInvalidInput hisSuccessContractInvalidInput);

}
