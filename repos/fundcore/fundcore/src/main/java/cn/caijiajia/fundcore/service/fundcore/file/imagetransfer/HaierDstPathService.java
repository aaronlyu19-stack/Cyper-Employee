package cn.caijiajia.fundcore.service.fundcore.file.imagetransfer;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by huangshimin on 2021-07-13.
 */
@Service
@SupportBank(value = BankEnum.HAIERCFC, supportBanks = {BankEnum.HAIERCASH})
public class HaierDstPathService implements DstPathService {

    private static final String PATH_FORMAT = "%s/%s/%s.jpg";

    @Override
    public Map<String, String> getDstPath(LendTransBo lendTransBo) {

        // 身份证作为文件名
        String date = DateFormatUtil.formatDateTime(DateFormatUtil.DF_YMD, lendTransBo.getLendProcess().getDocTime());
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Map<String, String> map = new HashMap<>(3);
        map.put(ID_BACK,  String.format(PATH_FORMAT, date, applyNo, "DOC54"));
        map.put(ID_FRONT,  String.format(PATH_FORMAT, date, applyNo, "DOC53"));
        map.put(LIVE_PHOTO,  String.format(PATH_FORMAT, date, applyNo, "DOC065"));
        return map;
    }
}
