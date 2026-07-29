package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * 协议明细拓展字段
 *
 * @author liuchenglong
 * @date 2025-09-09 11:33
 */
@Data
@Accessors(chain = true)
public class ContractDetailFileExtendInfo {
    /**
     * 渠道
     */
    private String channel;
    /**
     * 内部用户ID
     */
    private String uid;
    /**
     * 外部用户ID
     */
    private String cuid;
    /**
     * 渠道授信流水号
     */
    private String channelCreditApplySerial;
    /**
     * 内部授信流水号
     */
    private String lawId;
    /**
     * 授信申请日期
     */
    private String creditApplyDate;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 渠道放款流水号
     */
    private String channelLendSerial;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 放款流水
     */
    private String lendSerial;
    /**
     * 放款时间
     */
    private String lentDate;
    /**
     * 绑定的支付标识：如卡号
     */
    private String bindPayIdentifier;

    /**
     * 协议名称
     */
    private String contractName;

    /**
     * 协议明细对应授信或借款的申请日期
     */
    private String applyDate;

    /**
     * 从协议明细中获取拓展字段对象
     *
     * @param contractDetailFile 协议明细
     * @return 拓展字段对象
     */
    public static ContractDetailFileExtendInfo getContractDetailFileExtendInfo(ContractDetailFile contractDetailFile) {
        if (contractDetailFile == null || StringUtils.isBlank(contractDetailFile.getExtendInfo())) {
            return null;
        }
        return JSON.parseObject(contractDetailFile.getExtendInfo(), ContractDetailFileExtendInfo.class);
    }

}
