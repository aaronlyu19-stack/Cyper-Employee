package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.memoization.mainpage.LargeLoanInfoMemoizationService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/1/17\
 */
@Slf4j
@Service
public abstract class LargeLoanService implements IMainPageCardService {

    @Autowired
    private LargeLoanInfoMemoizationService largeLoanInfoMemoizationService;

    /**
     * 获取大额贷的信息
     */
    protected LargeLoanChannelInfo getLargeLoanInfo(String uid, BizTypeLimit largeLoanLimit) {
        LargeLoanInfoMemoizationService.Param param = LargeLoanInfoMemoizationService.Param.builder().uid(uid).largeLoanLimit(largeLoanLimit).build();
        return largeLoanInfoMemoizationService.get(param);
    }
}
