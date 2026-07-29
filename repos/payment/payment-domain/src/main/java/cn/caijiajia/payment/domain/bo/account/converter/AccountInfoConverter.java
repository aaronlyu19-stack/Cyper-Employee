package cn.caijiajia.payment.domain.bo.account.converter;

import org.springframework.stereotype.Component;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import cn.caijiajia.payment.common.req.account.GetAccountBalanceReq;
import cn.caijiajia.payment.common.req.account.GetAccountElectronicBillInfoReq;
import cn.caijiajia.payment.common.req.account.GetAccountElectronicBillInnerPathInfoReq;
import cn.caijiajia.payment.common.req.account.GetAccountTransInfoDetailReq;
import cn.caijiajia.payment.common.resp.account.AccountInfoResp;
import cn.caijiajia.payment.common.resp.account.BalanceInfoResp;
import cn.caijiajia.payment.common.resp.account.ElectronicBillInfoResp;
import cn.caijiajia.payment.common.resp.account.TransInfoResp;
import cn.caijiajia.payment.domain.bo.account.AccountBalanceInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountElectronicBillInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;

@Component
@Mapper(componentModel = "spring", uses = {AccountInfoConverter.class})
public interface AccountInfoConverter {

    /**
     * req 2 bo -------------- begin ----------------
     */
    @Mapping(source = "getAccountTransInfoDetailReq.pageInfoReq.currentPage", target = "currentPage")
    @Mapping(source = "getAccountTransInfoDetailReq.pageInfoReq.pageSize", target = "pageSize")
    QueryAccountDataInput mappingGetTransInfoReq2AccountDataInput(GetAccountTransInfoDetailReq getAccountTransInfoDetailReq);

    @Mapping(source = "getAccountElectronicBillInfoReq.pageInfoReq.currentPage", target = "currentPage")
    @Mapping(source = "getAccountElectronicBillInfoReq.pageInfoReq.pageSize", target = "pageSize")
    QueryAccountDataInput mappingGetElectronicBillInfoReq2AccountDataInput(GetAccountElectronicBillInfoReq getAccountElectronicBillInfoReq);

    /**
     * 映射请求入参到数据库查询入参
     *
     * @param req 请求入参
     *
     * @return 数据库查询入参
     */
    @Mapping(source = "req.pageInfoReq.currentPage", target = "currentPage")
    @Mapping(source = "req.pageInfoReq.pageSize", target = "pageSize")
    QueryAccountDataInput mappingGetElectronicBillInnerPathInfoReq2AccountDataInput(GetAccountElectronicBillInnerPathInfoReq req);

    @Mapping(source = "getAccountBalanceReq.pageInfoReq.currentPage", target = "currentPage")
    @Mapping(source = "getAccountBalanceReq.pageInfoReq.pageSize", target = "pageSize")
    QueryAccountDataInput mappingGetAccountBalanceReq2AccountDataInput(GetAccountBalanceReq getAccountBalanceReq);
    /**
     * req 2 bo -------------- begin ----------------
     */


    /**
     * bo 2 resp -------------- begin ----------------
     */
    @Mapping(source = "accountTransInfoBo.extJson", target = "extend")
    TransInfoResp mappingAccountTransInfoBo2Resp(AccountTransInfoBo accountTransInfoBo);

    ElectronicBillInfoResp mappingElectronicBillInfoBo2Resp(AccountElectronicBillInfoBo accountElectronicBillInfoBo);

    BalanceInfoResp mappingAccountBalanceInfoBo2Resp(AccountBalanceInfoBo accountBalanceInfoBo);

    AccountInfoResp mappingAccountInfoBo2Resp(AccountInfoBo accountInfoBo);
    /**
     * bo 2 resp -------------- end ----------------
     */

    /**
     * do 2 bo -------------- begin ----------------
     */
    AccountTransInfoBo mappingAccountTransInfoDo2Bo(AccountTransInfoDo accountTransInfoDo);

    List<AccountTransInfoBo> mappingListAccountTransInfoDo2Bo(List<AccountTransInfoDo> accountTransInfoDoList);

    @Mapping(source = "accountInfoDo.accountType", target = "accountTypeV2Enum")
    AccountInfoBo mappingAccountInfoDo2Bo(AccountInfoDo accountInfoDo);

    @Mapping(source = "accountInfoBo.accountTypeV2Enum", target = "accountType")
    AccountInfoDo mappingAccountInfoBo2Do(AccountInfoBo accountInfoBo);

    List<AccountElectronicBillInfoBo> mappingListAccountElectronicBillInfoDo2Bo(List<AccountElectronicBillInfoDo> accountElectronicBillInfoDoList);

    @Mapping(source = "accountElectronicBillInfoDo.transactionAmount", target = "incurredAmount")
    @Mapping(source = "accountElectronicBillInfoDo.transactionDate", target = "bankTransactionDate")
    AccountElectronicBillInfoBo mappingAccountElectronicBillInfoDo2Bo(AccountElectronicBillInfoDo accountElectronicBillInfoDo);

    List<AccountBalanceInfoBo> mappingListAccountBalanceInfoDo2Bo(List<AccountBalanceInfoDo> accountElectronicBillInfoDoList);

    AccountBalanceInfoBo mappingAccountBalanceInfoDo2Bo(AccountBalanceInfoDo accountBalanceInfoDo);

    /**
     * do 2 bo -------------- end ----------------
     */
}
