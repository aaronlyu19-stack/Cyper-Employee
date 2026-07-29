package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.userinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganUserLendAndRepayInfo {

    // zhongan 用户id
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
}
