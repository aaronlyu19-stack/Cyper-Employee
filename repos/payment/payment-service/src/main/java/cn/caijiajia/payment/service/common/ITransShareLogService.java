package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransShareLogBo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;

import java.util.List;

/**
 * trans share log 服务类
 *
 * @date 2021-09-24 16:40
 */
public interface ITransShareLogService {

    /**
     * 部分代扣金额参与分账业务配置校验
     *
     * @param mulShareInfoList
     * @param totalAmount
     */
    void partWithholdAmountShareBizConfigCheck(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode);

    /**
     * 所有代扣金额分配给bizCode对应的某个具体渠道
     * 校验条件:
     * 多方分账，分账类型 和 分账金额 不能为null
     * 分账总金额 = 总金额(amount)
     * 分账商户数量 及 业务类型 要和当前bizCode在页面上配置的一致
     *
     * @param mulShareInfoList 分账信息列表
     * @param totalAmount 总金额
     * @param bizCode 策略码
     * @param thirdPartyChannel 支付渠道
     */
    void allAmountShare4OneChannelCheck(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode, ThirdPartyChannel thirdPartyChannel);

    /**
     * 为某个具体渠道添加分账信息
     *
     * @param mulShareInfoList 分账信息列表
     * @param totalAmount 总金额
     * @param bizCode 策略码
     * @param thirdPartyChannel 支付渠道
     */
    void fullShareInfo4OneChannel(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode, ThirdPartyChannel thirdPartyChannel);

    /**
     * 查询 trans_log 关联的分账记录
     *
     * @param transSerial
     * @return
     */
    List<TransShareLogInfo> listByTransLogTransSerial(String transSerial);

    /**
     * 查询 trans_log 关联的分账记录
     *
     * @param transSerial
     * @return
     */
    List<TransShareLogInfo> listTransSerial(String transSerial, String merchSerial, TransResultStatus transResultStatus);

    /**
     * 初始化 share_info
     * @param transShareLogBo
     * @return
     */
    int initShareInfo(TransShareLogBo transShareLogBo);

    /**
     * 更具 trans_serial 更新分账结果
     *
     * @param transResultStatus
     * @param transSerial
     */
    void updateShareLogStatusByTransSerial(TransResultStatus transResultStatus, String transSerial);

    /**
     * 更新分账状态
     *
     * @param transShareLogInfo
     * @param transSerial
     * @param merchSerial
     * @return
     */
    int updateTransSerialMerchSerial(TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial);

    /**
     * 批量新增 trans_share_log
     *
     * @param transShareLogBo
     * @return
     */
    int batchInsert(TransShareLogBo transShareLogBo);

}
