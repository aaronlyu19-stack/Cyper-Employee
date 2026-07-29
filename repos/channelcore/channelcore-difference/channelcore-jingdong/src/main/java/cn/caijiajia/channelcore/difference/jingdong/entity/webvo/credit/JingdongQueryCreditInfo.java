package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongQueryCreditInfo extends JingdongBizInfo {
    private static final long serialVersionUID = 68501538437814289L;

    /** 紧急联系人*/
    @NotEmpty(message = "紧急联系人不为空")
    @Valid
    private List<JingdongLendSubmitRequest.EmergInfo> emergList;
}
