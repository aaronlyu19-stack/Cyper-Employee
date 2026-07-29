package cn.caijiajia.channelcore.difference.vivo.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoQueryCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1263646126009563623L;

    private List<CardResponse> bankCards;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardResponse{
        //银行机构信息
        private BankOrgInfo bankOrg;

        //参考合作方支持的银行机构列表中的编号
        private String bankCode;

        //和银行卡绑定的手机号
        private String mobilePhoneNo;

        //业务字典-银行机构中的银行名称
        private String bankName;

        //账户号，说明：带掩码
        private String cardNo;

        //放款和还款时默认使用的卡
        private Boolean isDefaultCard;

        //账户名
        private String userName;

        //合作方绑定卡id
        private String bankCardId;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankOrgInfo{
        //没有返回值时表示“无限额”
        private String deductionLimit;

        //0：支持四要素
        //1：支持三要素
        //2：都支持
        private Integer bankAuthType;

        //银行名称
        private String bankName;

        //false：扣款不需要验证
        //true：扣款需要验证（例如协议支付、快捷支付和代扣）
        private Boolean needDebit;

        //没有返回值时表示“无限额”
        private String dayDeductionLimit;

        //没有返回值时表示“无限额”
        private String weekDeductionLimit;

        //没有返回值时表示“无限额”
        private String monthDeductionLimit;

        //参考合作方支持的银行机构列表中的编号
        private String bankCode;
    }


}
