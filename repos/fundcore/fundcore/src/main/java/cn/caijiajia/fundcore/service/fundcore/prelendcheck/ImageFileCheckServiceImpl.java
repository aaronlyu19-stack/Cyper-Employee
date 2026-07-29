package cn.caijiajia.fundcore.service.fundcore.prelendcheck;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2020-03-06
 */
@Component
@SupportBank(value = BankEnum.CCICBANK,supportBanks = {BankEnum.XISHBANK, BankEnum.XIANBANK,BankEnum.FENQILEFUND,BankEnum.QINNOBANK, BankEnum.HAIERCFC, BankEnum.HAIERCASH, BankEnum.XISHANG})
public class ImageFileCheckServiceImpl implements PreLendCheckService {
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Override
    public CheckResult check(LendTransBo lendTransBo) {
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendTransBo.getLendForm().getUid());
        if (rsp == null || CollectionUtils.isEmpty(rsp.getLivePhotos()) || rsp.getIdCardBo() == null || StringUtils.isBlank(rsp.getIdCardBo().getIdCardFont()) || StringUtils.isBlank(rsp.getIdCardBo().getIdCardBack())) {
            // 增加日志监控
            LogMonitorUtil.log(LogMonitorUtil.ID_CARD_FILE_TRANSFER_BIZ_KEY, () -> {
                Map<String, String> paramsMap = new HashMap<>(8);
                paramsMap.put(LogMonitorUtil.MONITOR_KEY_BANK, lendTransBo.getBank());
                paramsMap.put(LogMonitorUtil.MONITOR_KEY_UID, lendTransBo.getUid());
                return paramsMap;
            });
            return CheckResult.builder().result(false).msg("用户缺失影像文件").build();
        }
        lendTransBo.setImageInfoResp(rsp);
        return CheckResult.builder().result(true).msg(SUCCESS).build();

    }
}
