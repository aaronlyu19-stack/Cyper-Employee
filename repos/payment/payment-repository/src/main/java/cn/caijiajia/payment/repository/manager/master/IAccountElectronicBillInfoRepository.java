package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import com.github.pagehelper.PageInfo;

import java.util.Date;
import java.util.List;

public interface IAccountElectronicBillInfoRepository {

    PageInfo<AccountElectronicBillInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, LoanTypeEnum loanTypeEnum);

    AccountElectronicBillInfoDo getAccountIdBankSerialNumber(String accountId, String bankSerialNumber);

    void insertOrUpdateBatchSelect(List<AccountElectronicBillInfoDo> accountTransInfoDoList);

    /**
     * 获取未下载的回执单列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param size      数量
     *
     * @return 列表
     */
    List<AccountElectronicBillInfoDo> listUnDownloadedByBillDate(Date startDate, Date endDate, int size);

    /**
     * 按 id 从小到大排序，指定开始、结束日期、最小 id 并指定数量的回执单列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param minId     最小id
     * @param size      数量
     *
     * @return 回执单列表
     */
    List<AccountElectronicBillInfoDo> listByDateAndMinId(Date startDate, Date endDate, long minId, int size);

    /**
     * 根据账户ID、开始日期、结束日期获取回执单
     *
     * @param accountIds 账户ID
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param pageNum    页码
     * @param pageSize   页大小
     *
     * @return 回执单
     */
    PageInfo<AccountElectronicBillInfoDo> listByAccountIdStartEndDate(List<String> accountIds,
                                                                      Date startDate,
                                                                      Date endDate,
                                                                      Integer pageNum,
                                                                      Integer pageSize);

    /**
     * 根据单据编号、开始日期、结束日期获取回执单
     * 单据编号：结算平台单据编号
     *
     * @param itemNo    单据编号
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageNum   页码
     * @param pageSize  页大小
     *
     * @return 回执单
     */
    PageInfo<AccountElectronicBillInfoDo> listByItemNoStartEndDate(String itemNo,
                                                                   Date startDate,
                                                                   Date endDate,
                                                                   Integer pageNum,
                                                                   Integer pageSize);

    /**
     * 获取待推送的回执单列表（已下载但未推送）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param size      数量
     * @param status    状态
     * @return 待推送的回执单列表
     */
    List<AccountElectronicBillInfoDo> listUnpushByTransDate(Date startDate, Date endDate, int size, String status);

}
