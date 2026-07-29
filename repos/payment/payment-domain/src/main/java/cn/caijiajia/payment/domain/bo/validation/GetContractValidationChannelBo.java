package cn.caijiajia.payment.domain.bo.validation;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author LiLinZhi
 * @date 2018-11-16 上午10:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetContractValidationChannelBo {

    private String uid;

    private String bankName;

    private String cardNo;

    private String cardType;

    private String assignChannel;

    private boolean isFilterSuccessChannel;

    private Set<ValidationChannel> contractSignSuccessChannels;

    /**
     * 本次签约-手机号
     */
    private String mobile;

    /**
     * 签约成功渠道支持重复签约
     */
    private boolean successChannelRepeatSignContract = false;

    /**
     * 协议签约场景
     */
    private String signContractScene;

    /**
     * 外部指定优先使用的签约渠道
     */
    private List<String> prioritySignChannelList;

    private String loanLifeToken;

    private long amount;

    /**
     * 交易来源渠道（app/api（vivo、duxiaoman 等））
     */
    private String channel;

    /**
     * 签约成功信息
     */
    private List<SignContractSuccessInfo> signContractSuccessInfoList;

    /**
     * 签约成功信息
     */
    @Setter
    @Getter
    public static class SignContractSuccessInfo {

        /**
         * 签约渠道
         */
        private ValidationChannel validationChannel;


        /**
         * 是否需要重新签约
         */
        private Boolean needReSignFlag = false;

        /**
         * 签约记录创建时间
         */
        private Date createdAt;

    }

    /**
     * 构建协议签约信息
     *
     * @param signContractSuccessList 所有协议签约成功信息
     * @return 策略入参，协议签约信息
     */
    public static List<GetContractValidationChannelBo.SignContractSuccessInfo> buildChannelBoSignContractInfo(List<SignContractInfoBo> signContractSuccessList) {
        if (CollectionUtils.isEmpty(signContractSuccessList)) {
            return null;
        }

        List<ValidationChannel>  signContractChannelEnumList = Lists.newArrayList();

        // 每个渠道取最新一条签约成功记录
        return signContractSuccessList.stream()
                .sorted(Comparator.comparing(SignContractInfoBo::getCreatedAt).reversed())
                .map(signContractInfoBo -> {
                    ValidationChannel signContractChannelEnum = signContractInfoBo.getSignContractChannelEnum();
                    if (signContractChannelEnumList.contains(signContractChannelEnum)) {
                        return null;
                    }
                    signContractChannelEnumList.add(signContractChannelEnum);
                    PaymentTransInfo.SignContractNoLog signContractNoLog = signContractInfoBo.getSignContractNoLog();
                    GetContractValidationChannelBo.SignContractSuccessInfo signContractSuccessInfo = new GetContractValidationChannelBo.SignContractSuccessInfo();
                    signContractSuccessInfo.setValidationChannel(signContractChannelEnum);
                    signContractSuccessInfo.setNeedReSignFlag(signContractNoLog.getNeedReSignFlag());
                    signContractSuccessInfo.setCreatedAt(signContractInfoBo.getCreatedAt());
                    return signContractSuccessInfo;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
