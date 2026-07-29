package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 文件上传响应
 *
 * @author: wuqingwu
 * @create: 2025/05/13 16:39
 */
@Setter
@Getter
public class UploadAccountResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 账户文件相关信息
     */
    private List<AccountFileDo> accountFileDos;
}
