package cn.caijiajia.fundcore.service.fundcore.contract.thridurl;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.contract.multi.CommonMultiContractUrlService;
import cn.caijiajia.fundcore.service.fundcore.contract.multi.JdGoldBarMultiContractUrlServiceImpl;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 多个协议，匹配返回一个
 *
 * @author liuchenglong
 * @date 2021/11/12 下午3:09
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DUXIAOMAN, supportBanks = {BankEnum.WLSKFUND, BankEnum.JDGOLDBAR,
        BankEnum.YQGFUND, BankEnum.SGFQ, BankEnum.JRFUND, BankEnum.ORANGEFUND,
        BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.XHQB, BankEnum.YXHFUND,BankEnum.QMQB,BankEnum.HXHFUND,BankEnum.ORANGEFUNDJJFF,
        BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.YINGXIAOHUA,BankEnum.HAIERGXJ,BankEnum.XHYFUND,
        BankEnum.GOMEFUND,BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2})
public class MultiInOneContractUrlServiceImpl implements IContractUrlService {

    @Autowired
    CommonMultiContractUrlService commonMultiContractUrlService;

    @Autowired
    JdGoldBarMultiContractUrlServiceImpl jdGoldBarMultiContractUrlService;

    @Resource
    private Configs configs;

    @Override
    public String buildContractUrl(ContractReq contractReq) {
        log.info("MultiInOneContractUrlServiceImpl#buildContractUrl的入参[{}]", JSON.toJSONString(contractReq));
        ListContractUrlReq listContractUrlReq = new ListContractUrlReq();
        listContractUrlReq.setBankEnum(contractReq.getBankEnum());
        listContractUrlReq.setContractType(contractReq.getContractType());
        listContractUrlReq.setOrderNo(contractReq.getKey());
        ListContractUrlResp listContractUrlResp = new ListContractUrlResp();
        if (BankEnum.JDGOLDBAR.name().equals(contractReq.getBankEnum())){
            listContractUrlResp = jdGoldBarMultiContractUrlService.buildMultiContractUrl(listContractUrlReq);
        }else {
            listContractUrlResp = commonMultiContractUrlService.buildMultiContractUrl(listContractUrlReq);
        }
        log.info("MultiInOneContractUrlServiceImpl#buildContractUrl中listContractUrlResp:{}", JSON.toJSONString(listContractUrlResp));
        if (Objects.isNull(listContractUrlResp) || CollectionUtils.isEmpty(listContractUrlResp.getContractList())) {
            return Strings.EMPTY;
        }
        Map<String, String> contractUrlFilterRegexMap = configs.getContractUrlFilterRegex();
        if (MapUtils.isEmpty(contractUrlFilterRegexMap)) {
            return Strings.EMPTY;
        }
        String contractUrlFilterRegex = contractUrlFilterRegexMap.get(contractReq.getBankEnum());
        if (StringUtils.isBlank(contractUrlFilterRegex)) {
            return Strings.EMPTY;
        }
        List<ListContractUrlResp.Contract> contractList = listContractUrlResp.getContractList();
        if (CollectionUtils.isEmpty(contractList)) {
            return Strings.EMPTY;
        }
        ListContractUrlResp.Contract contract = contractList.stream().filter(v ->
                Objects.equals(contractUrlFilterRegex, v.getContractName())
                        || v.getContractName().contains(contractUrlFilterRegex))
                .findFirst().orElse(null);
        return Objects.isNull(contract) ? Strings.EMPTY : contract.getUrl();
    }
}
