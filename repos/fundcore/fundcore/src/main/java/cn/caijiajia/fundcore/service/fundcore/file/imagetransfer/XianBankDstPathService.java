package cn.caijiajia.fundcore.service.fundcore.file.imagetransfer;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by huangshimin on 2020-09-01.
 */
@Service
@SupportBank(value = BankEnum.XIANBANK)
@Slf4j
public class XianBankDstPathService implements DstPathService {

    private static final String PATH_FORMAT = "%s/%s/%s.jpg";

    @Override
    public Map<String, String> getDstPath(LendTransBo lendTransBo) {

        // 身份证作为文件名
        String date = DateFormatUtil.formatDateTime(DateFormatUtil.DF_YMD, lendTransBo.getLendProcess().getDocTime());
        String applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        Map<String, String> map = new HashMap<>(3);
        map.put(ID_BACK,  String.format(PATH_FORMAT, "cert", date, applyNo + "_02"));
        map.put(ID_FRONT,  String.format(PATH_FORMAT, "cert", date, applyNo + "_01"));
        map.put(LIVE_PHOTO,  String.format(PATH_FORMAT, "faceCognition", date, applyNo + "_03"));
        return map;
    }
}
