package cn.caijiajia.payment.domain.dto.manage;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizCodeConfig {

    private Long id;

    /**
     * 业务编码
     */
    @NotBlank(message = "bizCode 不能为空")
    @Length(max = 64,message = "bizCode长度不能超过64")
    private String bizCode;
    /**
     * 业务名称
     */
    @NotBlank(message = "bizName 不能为空")
    private String bizName;

    /**
     * 业务描述
     */
    @NotNull(message = "bizDesc 不能为空")
    private String bizDesc;

    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;
    /**
     * 渠道支持的业务类型「渠道能力」
     */
    @NotNull(message = "channelBizType 不能为空")
    private BizTypeEnum channelBizType;
    /**
     * 业务类型启用状态，默认启用
     */
    @NotNull(message = "enabled 不能为空")
    private Boolean enabled;
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 主要记录支付渠道和商户号描述信息，方便数据库检索
     */
    @NotNull(message = "merchantName 不能为空")
    private String merchantName;

    /**
     * 扩展字段
     */
    private Extend extend;

    /**
     * 分账商户信息
     */
    private ShareMerchInfos shareMerchInfos;

    /**
     * 创建者
     */
    @NotBlank(message = "createdBy 不能为空")
    private String createdBy;
    /**
     * 更新者
     */
    @NotBlank(message = "updatedBy 不能为空")
    private String updatedBy;

    /**
     * 备注 或者表述
     */
    private String remark;


    private Integer edition;

    private Date createdAt;

    private Date updatedAt;

    public Extend fetchExtend() {
        if (extend == null) {
            extend = new Extend();
        }
        return extend;
    }

    @Data
    public static class Extend {

        /**
         * 分账信息
         */
        private ShareInfo shareInfo;
    }

    @Data
    public static class ShareMerchInfos {
        /**
         * 多方分账商户信息
         */
        private List<MulShareInfo> mulShareInfos;

        /**
         * 联合付款付款方商户号配置信息
         */
        private List<JointMerchPayConfigInfo> jointMerchPayConfigInfoList;
    }

    public ShareMerchInfos fetchShareMerchInfos() {
        if (shareMerchInfos == null) {
            shareMerchInfos = new ShareMerchInfos();
        }
        return shareMerchInfos;
    }


    public String getShareMerchTranslate(){
        boolean flag = BizTypeEnum.CONTRACT_WITHHOLD.equals(channelBizType) || BizTypeEnum.WITHHOLD.equals(channelBizType);
        if (!flag){
            return "";
        }
        if (Objects.nonNull(shareMerchInfos) && CollectionUtils.isNotEmpty(shareMerchInfos.getMulShareInfos())){
            return "是";
        }
        return "否";
    }

    /**
     * 用于比较两个 BizCode 是否相等
     * 该方法只比较
     * payChannel,channelBizType,ShareMerch，merchantId，enabled，shareMerchInfos 等属性的值
     * @param after
     * @return
     */
    public boolean compareField(BizCodeConfig after){
        if (!this.payChannel.equals(after.getPayChannel())){
            return false;
        }
        if (!this.getShareMerchTranslate().equals(after.getShareMerchTranslate())){
            return false;
        }
        if (!this.channelBizType.equals(after.channelBizType)){
            return false;
        }
        if (!this.merchantId.equals(after.merchantId)){
            return false;
        }
        if (!this.enabled.equals(after.enabled)){
            return false;
        }
        List<MulShareInfo> mulShareInfoList = Optional.ofNullable(shareMerchInfos).map(ShareMerchInfos::getMulShareInfos).orElse(null);
        List<MulShareInfo> afterMulShareInfoList = Optional.ofNullable(after.getShareMerchInfos()).map(ShareMerchInfos::getMulShareInfos).orElse(null);
        if (CollectionUtils.isNotEmpty(mulShareInfoList) && CollectionUtils.isNotEmpty(afterMulShareInfoList)){
            Map<String,String> shareMerchInfoMap = mulShareInfoList.stream().collect(Collectors.toMap(MulShareInfo::getShareCode,MulShareInfo::getMerchantId));
            Map<String,String> afterShareMerchInfoMap = afterMulShareInfoList.stream().collect(Collectors.toMap(MulShareInfo::getShareCode,MulShareInfo::getMerchantId));
            if (shareMerchInfoMap.size() != afterShareMerchInfoMap.size()){
                return false;
            }
            for (Map.Entry<String, String> entry : shareMerchInfoMap.entrySet()){
                String shareCode = entry.getKey();
                String merchantId = entry.getValue();
                if (!merchantId.equals(afterShareMerchInfoMap.get(shareCode))){
                    return false;
                }
            }
        }else if (CollectionUtils.isNotEmpty(mulShareInfoList) || CollectionUtils.isNotEmpty(afterMulShareInfoList)){
            return false;
        }
        return true;
    }

    public boolean isShareMerch(){
        boolean flag = BizTypeEnum.CONTRACT_WITHHOLD.equals(channelBizType) || BizTypeEnum.WITHHOLD.equals(channelBizType);
        if (!flag){
            return false;
        }
        if (Objects.nonNull(shareMerchInfos) && CollectionUtils.isNotEmpty(shareMerchInfos.getMulShareInfos())){
            return true;
        }
        return false;
    }

    /**
     * 是否联合付款
     * @return true 是联合付款 false 不是联合付款
     */
    public boolean isJointMerch() {
        boolean flag = BizTypeEnum.MERCH_PAY.equals(channelBizType) || BizTypeEnum.CORPORATE_MERCH_PAY.equals(channelBizType);
        if (!flag) {
            return false;
        }
        if (Objects.nonNull(shareMerchInfos)
                && CollectionUtils.isNotEmpty(shareMerchInfos.getJointMerchPayConfigInfoList())) {
            return true;
        }
        return false;
    }
}
