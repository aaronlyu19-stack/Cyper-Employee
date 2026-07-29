package cn.caijiajia.channelcore.difference.vivo.entity.webvo.userinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoUserLendAndRepayInfo {

    // vivo 用户id
    private String openIId;

    //内部借款订单号
    private String innerLendOrderId;

    //外部借款订单号
    private String outLendOrderId;

    //内部还款流水号
    private String innerRepaySerial;

    //外部还款流水号
    private String outRepaySerial;
}
