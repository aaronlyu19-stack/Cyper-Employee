package cn.caijiajia.fundcore.service.standard.creditlimit;

import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.configuration.CreditConfigs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @desc ：通用授信额度 专业会计师
 * @auth ：mickey
 * @date ：2022/11/28
 **/
@Slf4j
@Service
public class CreditLimitAccountant extends AbstractCreditLimitAccountant {


    @Autowired
    public CreditConfigs creditConfigs;

    /**
     * 符合条件的 才可以发offer
     * @param context
     * @return
     */
    public boolean offer(CreditLimitAccountantContext context){
        return true;
    }

    public  int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public enum Level {

        HIGH_LEVEL(1),
        MIDDLE_LEVEL(2),
        LOW_LEVEL(3),
        BASIC_LEVEL(99);

        private int level;
    }
}
