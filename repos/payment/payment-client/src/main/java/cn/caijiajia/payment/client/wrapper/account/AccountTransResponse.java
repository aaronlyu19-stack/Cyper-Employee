package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountTransVo;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 账户交易响应
 *
 * @author: wuqingwu
 * @create: 2025/08/22 15:09
 */
@Setter
@Getter
public class AccountTransResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 总条数
     */
    private Integer totalNum;
    /**
     * 每页条数
     */
    private Integer pageSize;
    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 账户交易列表
     */
    private List<AccountTransVo> accountTransVoList;
}


