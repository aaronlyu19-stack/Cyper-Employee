package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import lombok.Data;

import java.util.List;

/**
 * 文件上传请求
 *
 * @author: wuqingwu
 * @create: 2025/05/13 16:39
 */
@Data
public class UploadAccountRequest extends BasePayGwRequest {

    /**
     * 和渠道交互流水号
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 账户文件相关信息
     */
    private List<AccountFileDo> accountFileDos;

    /**
     * 账户明细信息
     */
    private AccountDetailDo accountDetailDo;
}
