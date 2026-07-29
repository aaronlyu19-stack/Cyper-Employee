package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;


@Data
@NoArgsConstructor
public class ZhxQueryCardResponse extends DefaultResponseBody {
    private String userId;
    private List<QueryCardResponse.CardResponse> bankCardList;

    @Data
    public static class CardResponse{
        private String bankNo;//银行编号-银行卡开户行（例如：ICBC,CMB等）,还呗支持的银行列表见附录

        private String bankName;//银行名称	String	Y
        private String cardNo;//银行卡号--银行卡号（完整卡号）

        private String cardType;//银行卡类型-DEBIT：储蓄卡   CREDIT：信用卡

        private int isDefaultCard=0;//若支持换卡还款，此字段必传。1=主卡，0=非主卡

        private int signStatus=0;//	签约状态	1：已签约 0：未签约

        private String mobile;

        private String cardId; //中台卡ID

        private String userName; //姓名

        private String idNo; //身份证号

        private String assetBank;//签约资方
        /**
         * 更新时间
         */
        private Date updatedAt;

        /**
         * 绑卡流水号
         */
        private String serial;
        /**
         * 绑卡流水号
         */
        private String channel;
    }

}
