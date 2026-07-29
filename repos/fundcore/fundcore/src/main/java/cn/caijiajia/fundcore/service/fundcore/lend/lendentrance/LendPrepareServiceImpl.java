package cn.caijiajia.fundcore.service.fundcore.lend.lendentrance;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 处理秦农授信放款请求号
 *
 * @author 胡彪
 * @date 2020-03-06
 */
@Component
@SupportBank(value = BankEnum.QINNOBANK,supportBanks = {BankEnum.SHTRUST})
public class LendPrepareServiceImpl implements LendEntranceService {

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public void handle(LendTransBo lendTransBo) {

        //提前生成流水号
        String applyNo = sequenceUtil.getSeqNo(lendTransBo.getLendForm().getBank(), BizSupportEnum.LEND);
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjServerException(1001, "获取流水号失败");
        }
        lendTransBo.getLendProcess().setApplyNo(applyNo);
        lendTransBo.getLendProcess().setCreditApplyNo(applyNo);
        //用于影像文件及协议上传路径
        lendTransBo.getLendProcess().setDocTime(new Date());
    }
}
