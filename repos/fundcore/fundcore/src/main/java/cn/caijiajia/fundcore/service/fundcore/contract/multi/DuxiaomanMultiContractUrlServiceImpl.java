package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.MultiInOneContractUrlServiceImpl;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 度小满协议查询
 * * <p>
 * * 注：由{@link MultiInOneContractUrlServiceImpl} 迁移而来
 * * </p>
 *
 * @author liuchenglong
 * @date 2024/03/28/15:20
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DUXIAOMAN, supportBanks = {BankEnum.WLSKFUND,
        BankEnum.YQGFUND, BankEnum.SGFQ, BankEnum.JRFUND, BankEnum.ORANGEFUND,
        BankEnum.XYFUND, BankEnum.XHQB, BankEnum.YXHFUND, BankEnum.QMQB, BankEnum.HXHFUND})
@RequiredArgsConstructor
public class DuxiaomanMultiContractUrlServiceImpl implements MultiContractUrlService {

    private final CommonMultiContractUrlService commonMultiContractUrlService;

    private final Configs configs;

    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        return commonMultiContractUrlService.buildMultiProtocolTemp(contractReq);
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        ListContractUrlResp listContractUrlResp = commonMultiContractUrlService.buildMultiContractUrl(contractReq);
        log.info("DuxiaomanMultiContractUrlServiceImpl#buildMultiContractUrl中listContractUrlResp:{}",
                JSON.toJSONString(listContractUrlResp));
        if (Objects.isNull(listContractUrlResp) || CollectionUtils.isEmpty(listContractUrlResp.getContractList())) {
            return listContractUrlResp;
        }
        String contractUrlFilterRegex = Optional.ofNullable(configs.getContractUrlFilterRegex())
                .map(v -> v.get(contractReq.getBankEnum()))
                .orElse(null);
        if (StringUtils.isBlank(contractUrlFilterRegex)) {
            return listContractUrlResp;
        }
        List<ListContractUrlResp.Contract> contractList = listContractUrlResp.getContractList().stream()
                .filter(v -> Objects.nonNull(v.getContractName())
                        && (Objects.equals(contractUrlFilterRegex, v.getContractName())
                        || v.getContractName().contains(contractUrlFilterRegex)))
                .collect(Collectors.toList());
        listContractUrlResp.setContractList(contractList);
        return listContractUrlResp;
    }
}
