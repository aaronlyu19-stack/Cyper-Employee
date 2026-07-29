package cn.caijiajia.payment.service.account;

import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.common.resp.account.ElectronicBillInnerPathInfoResp;
import cn.caijiajia.payment.domain.bo.account.AccountBalanceInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountElectronicBillInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.account.CreatAccountDataSyncTaskInput;
import cn.caijiajia.payment.domain.bo.account.CreatAccountDataSyncTaskOutput;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncInput;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncOutput;
import cn.caijiajia.payment.domain.bo.account.GetCurrentBalanceInfoOutput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoInput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoOutput;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataOutput;

public interface IAccountDataService {

    /**
     * 获取交易信息
     *
     * @param queryAccountDataInput
     * @return
     */
    QueryAccountDataOutput<AccountTransInfoBo> getTransInfoDetail(QueryAccountDataInput queryAccountDataInput);

    QueryAccountDataOutput<AccountElectronicBillInfoBo> getElectronicBillInfo(QueryAccountDataInput queryAccountDataInput);

    /**
     * 电子回单内部存储地址查询
     *
     * @param queryAccountDataInput 查询条件
     *
     * @return 电子回单信息
     */
    CommonResp<ElectronicBillInnerPathInfoResp> getElectronicBillInnerPathInfo(QueryAccountDataInput queryAccountDataInput);

    /**
     * 历史余额查询
     *
     * @param queryAccountDataInput
     * @return
     */
    QueryAccountDataOutput<AccountBalanceInfoBo> getBalanceInfo(QueryAccountDataInput queryAccountDataInput);

    /**
     * 实时余额查询
     *
     * @param queryAccountDataInput
     * @return
     */
    GetCurrentBalanceInfoOutput getCurrentBalanceInfo(QueryAccountDataInput queryAccountDataInput);

    CreatAccountDataSyncTaskOutput creatAccountDataSyncTask(CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput);

    GetDataSourceInfoOutput getDataSourceInfo(GetDataSourceInfoInput getDataSourceInfoInput);

    /**
     * 历史余额查询
     *
     * @param execDataSyncInput
     * @return
     */
    ExecDataSyncOutput execBalanceDataSync(ExecDataSyncInput execDataSyncInput);

    ExecDataSyncOutput execTransInfoDataSync(ExecDataSyncInput execDataSyncInput);

    ExecDataSyncOutput execElectronicBillDataSync(ExecDataSyncInput execDataSyncInput);

}
