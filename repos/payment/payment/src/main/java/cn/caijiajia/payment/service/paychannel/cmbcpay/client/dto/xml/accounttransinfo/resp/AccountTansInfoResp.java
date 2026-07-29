package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp;

import cn.caijiajia.payment.common.req.account.BreakPointInfoBo;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlType
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "CMBSDKPGK")
public class AccountTansInfoResp implements IBaseResult {

    @XmlElement(name = "INFO", required = true)
    private AccountTansInfoRespInfo info;

    @XmlElement(name = "NTSTLLSTZ", required = true)
    private List<AccountTansInfoRespNtqtsinfz> ntstllstzList;

    /**
     * 断点信息，根据断点判断是否需要继续查询
     */
    private BreakPointInfoBo breakPointInfoResp;

    /**
     * 断点信息，查询账号下子账号信息
     */
    private List<BreakPointInfoBo> subBreakPointInfoRespList;

}
