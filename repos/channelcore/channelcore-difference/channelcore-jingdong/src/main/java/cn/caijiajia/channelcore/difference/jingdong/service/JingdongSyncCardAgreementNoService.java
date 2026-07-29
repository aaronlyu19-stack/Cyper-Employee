package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongQueryCardInfoBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongBankCardInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;


/**
 * 银行卡查询同步协议号
 */
@Service
@Slf4j
public class JingdongSyncCardAgreementNoService extends BaseApiDataFixService implements IApiDataFixService {

    @Resource
    private ValidationFeignClient validationFeignClient;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public String fixType() {
        return "SYNC_CARD_AGREEMENT_NO";
    }

    /**
     * 根据提供的外部数据进行修复操作
     * 该方法通过解析外部数据为JSON对象，提取其中的修复数据数组，并对数组中的每个元素进行查询和同步处理
     *
     * @param externalData 外部数据字符串，包含需要修复的数据信息
     */
    @Override
    public void fixByJob(String externalData) {
        // 将外部数据字符串解析为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);

        // 获取JSON对象中的fixData数组
        JSONArray fixData = jsonObject.getJSONArray("fixData");
        // 遍历fixData数组，对每个元素进行查询和同步处理
        fixData.forEach(e -> queryAndSync(JSON.parseObject(String.valueOf(e), Map.class)));
    }


    /**
     * 使用设计良好的策略从不同来源修复数据
     * 此方法首先尝试使用外部数据异步修复问题，
     * 如果不可行，则从对象存储服务（OSS）文件中修复，
     * 最后，查询并同步数据以确保一致性
     *
     * @param externalData 外部数据，用于尝试修复的初始信息
     */
    @Override
    public void fixByDp(String externalData) {
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, this::queryAndSync));
    }


    /**
     * 查询并同步银行卡信息
     * 该方法主要用于查询用户的银行卡信息，并将其同步到相关签约服务中
     *
     * @param data 包含用户信息的数据映射表，包括uid、channel、userId和serial等键
     */
    public void queryAndSync(Map<String, String> data) {
        // 从数据映射表中获取用户ID
        String uid = data.get("uid");
        // 从数据映射表中获取渠道信息
        String channel = data.get("channel");
        // 从数据映射表中获取用户标识
        String userId = data.get("userId");
        // 从数据映射表中获取序列号
        String serial = data.get("serial");
        // 查询并获取京东银行卡信息
        JingdongBankCardInfo jingdongBankCardInfo = queryBankCardInfo(userId, serial, channel);
        if (Objects.isNull(jingdongBankCardInfo)) {
            return;
        }
        // 获取渠道参数
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        // 初始化共享签约请求对象
        ShareSignContractReq shareSignContractReq = new ShareSignContractReq();
        // 设置资金方渠道
        shareSignContractReq.setShareFund(channel);
        // 设置用户ID
        shareSignContractReq.setUid(uid);
        // 设置用户姓名
        shareSignContractReq.setName(jingdongBankCardInfo.getUsername());
        // 设置用户手机号
        shareSignContractReq.setMobile(jingdongBankCardInfo.getUserTel());
        // 设置用户证件号码
        shareSignContractReq.setCertificateNo(jingdongBankCardInfo.getCertificateNo());
        // 初始化签约信息列表
        shareSignContractReq.setSignContractInfos(Lists.newArrayList(
                ShareSignContractReq.SignContractInfo.builder()
                        // 设置银行卡号
                        .cardNo(jingdongBankCardInfo.getCardNo())
                        // 设置银行名称
                        .bankName(jingdongBankCardInfo.getBankName())
                        // 设置卡类型为借记卡
                        .cardType(CardTypeEnum.DEBIT)
                        // 设置合同号
                        .contractNo(jingdongBankCardInfo.getAgreementNo())
                        // 设置第三方渠道为微信支付
                        .thirdPartyChannel(ThirdPartyChannel.WYZXPAY)
                        // 设置是否需要校验合同号
                        .needCheckContractNo(true)
                        // 设置商户ID
                        .merchId(channelParam.getString("merchId"))
                        .build()
        ));
        // 尝试保存共享签约信息，若发生异常则记录日志并抛出服务异常
        try {
            validationFeignClient.batchSaveShareSignContract(shareSignContractReq);
        } catch (Exception e) {
            log.warn("绑卡保存代扣协议号异常..", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR);
        }
    }

    /**
     * 查询银行卡信息
     * <p>
     * 本方法用于通过调用第三方接口查询给定用户的银行卡信息主要流程包括:
     * 1. 根据用户ID和序列号构建查询请求对象
     * 2. 调用第三方接口查询银行卡信息
     * 3. 处理查询结果，包括错误处理和结果解析
     *
     * @param userId  用户ID，用于识别用户
     * @param serial  银行卡序列号，用于识别银行卡
     * @param channel 通道标识，用于指定数据通道
     * @return 返回解析后的银行卡信息，若查询失败或错误将返回null或抛出异常
     * @throws ServiceException 当查询失败且错误不可忽略时抛出此异常
     */
    private JingdongBankCardInfo queryBankCardInfo(String userId, String serial, String channel) {
        // 构建调额通知第三方请求对象
        JingdongQueryCardInfoBo notify = JingdongQueryCardInfoBo.builder()
                .userId(userId)
                .paymentNo(serial)
                .build();

        // 调用第三方接口查询银行卡信息
        String result = commonService.egressPost(channel, "queryBankCardInfo", notify, String.class);

        String bankCardInfo = JSONPath.read(result, "$.bizInfo.bankCardInfo", String.class);

        if (StringUtils.isBlank(bankCardInfo)) {
            log.warn("queryBankCardInfo warn , quest {} , resp {} ", JSON.toJSONString(notify), result);
            return null;
        }

        return JSON.parseObject(bankCardInfo, JingdongBankCardInfo.class);
    }
}
