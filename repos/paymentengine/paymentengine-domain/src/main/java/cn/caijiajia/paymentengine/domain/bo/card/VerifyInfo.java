package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import lombok.*;

import java.util.Date;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyInfo {

    private String verifySerial;
    private String transSerial;
    private String uid;
    private VerifyTypeEnum verifyType;
    private String verifyToken;
    private VerifyStatusEnum verifyStatus;
    private TransChannelEnum transChannel;
    private BankEnum assetBank;
    private String assetId;
    private String verifyCode;
    private String verifyMsg;
    private Date submitAt;
    private Date finishedAt;
    private VerifyExtInfo extInfo;
    private Byte edition;
    private Date createdAt;
    private Date updatedAt;

    public VerifyExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = VerifyExtInfo.deepClone(null);
        }
        return extInfo;
    }
}