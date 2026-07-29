package cn.caijiajia.payment.repository.dto.converter;

import cn.caijiajia.payment.common.bo.mgr.account.AccountExtBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransExportBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.req.paymgr.account.ModifyAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.SaveAccountDetailReq;
import cn.caijiajia.payment.common.req.paymgr.account.SubmitOpenAccountReq;
import cn.caijiajia.payment.common.resp.paymgr.account.*;
import cn.caijiajia.payment.domain.dto.account.*;
import cn.caijiajia.payment.repository.dto.TAccount;
import cn.caijiajia.payment.repository.dto.TAccountDetail;
import cn.caijiajia.payment.repository.dto.TAccountFile;
import cn.caijiajia.payment.repository.dto.TAccountLog;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.NumberUtil;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;

/**
 * 账户映射类
 *
 * @author: wuqingwu
 * @create: 2025/05/07 20:27
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {NumberUtil.class,DateUtil.class},
        uses = AccountMapping.class)
public interface AccountMapping {

    AccountMapping INSTANCE = Mappers.getMapper(AccountMapping.class);

    default String coverAccountLogExtBo(AccountLogExtBo accountLogExtBo) {
        if(accountLogExtBo == null){
            return null;
        }
        return JSON.toJSONString(accountLogExtBo);
    }

    default AccountLogExtBo coverAccountLogExtBo(String json) {
        if (StringUtils.isBlank(json)){
            return null;
        }
        return JSON.parseObject(json, AccountLogExtBo.class);
    }

    default AccountExtBo coverAccountExtBo(String json) {
        if (StringUtils.isBlank(json)){
            return null;
        }
        return JSON.parseObject(json, AccountExtBo.class);
    }

    default String coverAccountExtBo(AccountExtBo accountExtBo) {
        if(accountExtBo == null){
            return null;
        }
        return JSON.toJSONString(accountExtBo);
    }



    AccountDetailDo convertAccountDetailDo(SubmitOpenAccountReq submitOpenAccountrReq);

    @Mapping(target = "accountVoList", source = "accountPage.records")
    QueryAccountListResp convertQueryAccountListResp(PagingResult<AccountVo> accountPage);

    @Mapping(target = "extInfo", expression = "java(coverAccountExtBo(accountDo.getExtInfo()))")
    TAccount convertTAccount(AccountDo accountDo);

    @Mapping(target = "extInfo", expression = "java(coverAccountExtBo(tAccount.getExtInfo()))")
    AccountDo convertAccountDo(TAccount tAccount);


    List<AccountDo> convertAccountDoList(List<TAccount> tAccounts);



    @Mapping(target = "page", source = "tAccountPageInfo.pageNum")
    @Mapping(target = "pageSize", source = "tAccountPageInfo.pageSize")
    @Mapping(target = "pageCount", source = "tAccountPageInfo.pages")
    @Mapping(target = "recordCount", source = "tAccountPageInfo.total")
    @Mapping(target = "hasMore", source = "tAccountPageInfo.hasNextPage")
    @Mapping(target = "records", source = "tAccountPageInfo.list")
    PagingResult<AccountVo> convertAccountPagingResult(PageInfo<TAccount> tAccountPageInfo);


    @Mapping(target = "processInstId", expression = "java(accountDo.fetchExtInfo().getProcessInstId())")
    AccountVo accountDoToAccountVo(AccountDo accountDo);

    TAccountFile convertTAccountFile(AccountFileDo accountFileDo);

    List<AccountFileDo> convertAccountDetailDoList(List<TAccountFile> tAccountFiles);

    TAccountDetail convertTAccountDetailDo(AccountDetailDo accountDetailDo);

    AccountDetailDo convertAccountDetailDo(TAccountDetail tAccountDetail);

    AccountDetailDo convertAccountDetailDo(SaveAccountDetailReq req);

    List<AccountVo> convertAccountVoList(List<AccountDo> accountDos);

    AccountFullInfoResp convertAccountFullInfoResp(AccountDo accountDo);

    AccountDetailVo convertAccountDetailVo(AccountDetailDo accountDetailDo);

    List<AccountFileVo> convertAccountFileVoList(List<AccountFileDo> accountFileDos);

    @Mapping(target = "page", source = "tAccountPageInfo.pageNum")
    @Mapping(target = "pageSize", source = "tAccountPageInfo.pageSize")
    @Mapping(target = "pageCount", source = "tAccountPageInfo.pages")
    @Mapping(target = "recordCount", source = "tAccountPageInfo.size")
    @Mapping(target = "hasMore", source = "tAccountPageInfo.hasNextPage")
    @Mapping(target = "records", source = "tAccountPageInfo.list")
    AccountBalanceListResp convertAccountBalanceResp(PageInfo<AccountBalanceInfoDo> tAccountPageInfo);

    @Mapping(target = "extInfo", expression = "java(coverAccountLogExtBo(accountLogDo.getExtInfo()))")
    @Mapping(target = "message", expression = "java(subStr(accountLogDo.getMessage()))")
    TAccountLog convertTAccountLog(AccountLogDo accountLogDo);

    default String subStr(String message){
        if(StringUtils.isBlank(message)){
            return message;
        }
        return message.length()>127 ? message.substring(0,127) : message;
    }

    @Mapping(target = "extInfo", expression = "java(coverAccountLogExtBo(tAccountLog.getExtInfo()))")
    AccountLogDo convertAccountLogDo(TAccountLog tAccountLog);

    @Mapping(target = "accountLogVoList", source = "accountLogPage.records")
    QueryAccountLogListResp convertQueryAccountLogListResp(PagingResult<AccountLogVo> accountLogPage);

    @Mapping(target = "page", source = "tAccountLogPage.pageNum")
    @Mapping(target = "pageSize", source = "tAccountLogPage.pageSize")
    @Mapping(target = "pageCount", source = "tAccountLogPage.pages")
    @Mapping(target = "recordCount", source = "tAccountLogPage.total")
    @Mapping(target = "hasMore", source = "tAccountLogPage.hasNextPage")
    @Mapping(target = "records", source = "tAccountLogPage.list")
    PagingResult<AccountLogVo> convertAccountLogVoPage(PageInfo<TAccountLog> tAccountLogPage);

    @Mapping(target = "processInstId", expression = "java(coverAccountLogExtBo(tAccountLog.getExtInfo()).getProcessInstId())")
    AccountLogVo convertAccountLogVo(TAccountLog tAccountLog);

    List<AccountTransExportBo> convertAccountTransExportBoList(List<AccountTransVo> accountTransVos);





    @Mapping(target = "transAmount", expression = "java(NumberUtil.convertToThousandth(accountTransVo.getTransAmount()))")
    @Mapping(target = "accountBalance", expression = "java(NumberUtil.convertToThousandth(accountTransVo.getAccountBalance()))")
    AccountTransExportBo convertAccountTransExportBo(AccountTransVo accountTransVo);

    AccountLogExtBo convertModifyAccountBo(ModifyAccountReq modifyAccountReq);
}
