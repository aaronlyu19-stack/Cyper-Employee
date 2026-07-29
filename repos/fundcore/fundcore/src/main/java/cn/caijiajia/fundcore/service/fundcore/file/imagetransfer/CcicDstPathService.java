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
 * @author 胡彪
 * @date 2020-03-05
 */
@Service
@SupportBank(value = BankEnum.CCICBANK)
@Slf4j
public class CcicDstPathService implements DstPathService {

    private static final String PATH_FORMAT = "/income/upload/image/%s/7017_BACKPAY_%s_%s.jpg";


    @Override
    public Map<String, String> getDstPath(LendTransBo lendTransBo) {

        String date = DateFormatUtil.formatDateTime(DateFormatUtil.DF_YMD, lendTransBo.getLendProcess().getDocTime());
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Map<String, String> map = new HashMap<>();
        map.put(ID_BACK, String.format(PATH_FORMAT, date, applyNo, "IdBack"));
        map.put(ID_FRONT, String.format(PATH_FORMAT, date, applyNo, "IdFront"));
        map.put(LIVE_PHOTO, String.format(PATH_FORMAT, date, applyNo, "FaceFront"));
        return map;
    }
}
