package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.account.*;

/**
 * 账户管理
 *
 * @author: wuqingwu
 * @create: 2025/05/09 15:24
 */
public interface IAccountManagePayGwClient {
    /**
     * 上传文件
     *
     * @param uploadAccountRequest 文件上传请求
     * @return 上传结果
     */
    UploadAccountResponse uploadFile(UploadAccountRequest uploadAccountRequest);

    /**
     * 开户申请
     *
     * @param applyOpenAccountRequest 开户请求参数
     * @return 开户结果
     */
    ApplyOpenAccountResponse applyOpenAccount(ApplyOpenAccountRequest applyOpenAccountRequest);

    /**
     * 二次开户申请
     *
     * @param secondOpenAccountRequest 开户请求
     * @return 开户结果
     */
    ApplyOpenAccountResponse secondOpenAccount(SecondOpenAccountRequest secondOpenAccountRequest);

    /**
     * 开户结果查询
     *
     * @param queryOpenAccountRequest 开户结果查询请求
     * @return 开户结果
     */
    ApplyOpenAccountResponse queryOpenAccount(QueryOpenAccountRequest queryOpenAccountRequest);

    /**
     * 打款验证
     *
     * @param accountVerifyRequest 打款验证请求
     * @return 打款验证结果
     */
    AccountVerifyResponse accountVerify(AccountVerifyRequest accountVerifyRequest);

    /**
     * 查询账户余额
     *
     * @param accountBalanceRequest 账户余额查询请求
     * @return 余额信息
     */
    AccountBalanceResponse queryAccountBalance(AccountBalanceRequest accountBalanceRequest);

    /**
     * 查询账户交易
     *
     * @param accountTransRequest 账户交易查询请求
     * @return 交易信息
     */
    AccountTransResponse queryAccountTrans(AccountTransRequest accountTransRequest);
    /**
     * 修改账户
     *
     * @param updateAccountRequest 修改账户请求
     * @return 更改结果
     */
    AccountVerifyResponse updateAccount(UpdateAccountRequest updateAccountRequest);
}
