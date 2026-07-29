package cn.caijiajia.channelcore.difference.didi.entity.webvo.userinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiUserLendAndRepayInfo {

    // vivo 用户id
    private String userNo;

    //内部借款订单号
    private String innerLendOrderId;

    //外部借款订单号
    private String outLendOrderId;

    //内部还款流水号
    private String innerRepaySerial;

    //外部还款流水号
    private String outRepaySerial;

    //银行卡号
    private String bankCardNo;

    //期数
    private int stage;

    //资方id
    private String assetId;

    //放款时间
    private Date lentTime;

    //还款来源
    private String repayFrom;

    //借款金额
    private int amount;

    //用户姓名
    private String name;

    //(注册)手机号
    private String mobile;

    //支用状态
    private String loanStatus;

    //(银行预留)手机号
    private String bankMobile;
}
